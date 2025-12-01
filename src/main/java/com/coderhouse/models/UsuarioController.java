package com.coderhouse.models;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/usuarios")
@Tag(
    name = "Gestión de Usuarios", 
    description = "API REST para operaciones CRUD de usuarios. Permite registrar, consultar, actualizar y eliminar usuarios del sistema."
)
public class UsuarioController {
    
    @Autowired
    private UsuarioRepository repository;
    
    @Operation(
        summary = "Registrar un nuevo usuario",
        description = "Crea un nuevo usuario en el sistema. Valida que el email sea único antes de registrar. Si el email ya existe, retorna un mensaje de error."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Usuario registrado exitosamente o error si el email ya existe",
            content = @Content(
                mediaType = "text/plain",
                examples = {
                    @ExampleObject(
                        name = "Éxito",
                        value = "Usuario registrado exitosamente"
                    ),
                    @ExampleObject(
                        name = "Email duplicado",
                        value = "Error: El email ya existe"
                    )
                }
            )
        )
    })
    @PostMapping
    public String registrar(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Datos del usuario a registrar. El email debe ser único en el sistema.",
                required = true,
                content = @Content(
                    schema = @Schema(implementation = Usuario.class),
                    examples = @ExampleObject(
                        name = "Ejemplo de usuario",
                        value = "{\n  \"nombre\": \"Juan Pérez\",\n  \"email\": \"juan.perez@example.com\",\n  \"password\": \"MiPassword123!\"\n}"
                    )
                )
            )
            @RequestBody Usuario usuario) {
        if (repository.existsByEmail(usuario.getEmail())) {
            return "Error: El email ya existe";
        }
        repository.save(usuario);
        return "Usuario registrado exitosamente";
    }
    
    @Operation(
        summary = "Listar todos los usuarios",
        description = "Obtiene una lista completa de todos los usuarios registrados en el sistema. Retorna un array con todos los usuarios existentes."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Lista de usuarios obtenida exitosamente",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = Usuario.class),
                examples = @ExampleObject(
                    name = "Lista de usuarios",
                    value = "[\n  {\n    \"id\": 1,\n    \"nombre\": \"Juan Pérez\",\n    \"email\": \"juan@example.com\",\n    \"password\": \"pass123\"\n  },\n  {\n    \"id\": 2,\n    \"nombre\": \"María García\",\n    \"email\": \"maria@example.com\",\n    \"password\": \"pass456\"\n  }\n]"
                )
            )
        )
    })
    @GetMapping
    public List<Usuario> listar() {
        return repository.findAll();
    }
    
    @Operation(
        summary = "Obtener usuario por ID",
        description = "Busca y retorna un usuario específico mediante su ID único. Si el usuario no existe, retorna null."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Usuario encontrado exitosamente",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = Usuario.class),
                examples = @ExampleObject(
                    name = "Usuario encontrado",
                    value = "{\n  \"id\": 1,\n  \"nombre\": \"Juan Pérez\",\n  \"email\": \"juan@example.com\",\n  \"password\": \"pass123\"\n}"
                )
            )
        ),
        @ApiResponse(
            responseCode = "404", 
            description = "Usuario no encontrado - El ID proporcionado no existe en el sistema",
            content = @Content(mediaType = "application/json")
        )
    })
    @GetMapping("/{id}")
    public Usuario obtener(
            @Parameter(
                description = "ID único del usuario a buscar", 
                required = true, 
                example = "1"
            )
            @PathVariable Long id) {
        return repository.findById(id).orElse(null);
    }
    
    @Operation(
        summary = "Actualizar usuario existente",
        description = "Actualiza todos los datos de un usuario existente mediante su ID. Primero valida que el usuario exista antes de realizar la actualización."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Usuario actualizado exitosamente o error si no se encuentra",
            content = @Content(
                mediaType = "text/plain",
                examples = {
                    @ExampleObject(
                        name = "Actualización exitosa",
                        value = "Usuario actualizado"
                    ),
                    @ExampleObject(
                        name = "Usuario no encontrado",
                        value = "Error: Usuario no encontrado"
                    )
                }
            )
        )
    })
    @PutMapping("/{id}")
    public String actualizar(
            @Parameter(
                description = "ID del usuario a actualizar", 
                required = true, 
                example = "1"
            )
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Nuevos datos del usuario. Se reemplazarán todos los campos del usuario.",
                required = true,
                content = @Content(
                    schema = @Schema(implementation = Usuario.class),
                    examples = @ExampleObject(
                        name = "Datos actualizados",
                        value = "{\n  \"nombre\": \"Juan Carlos Pérez\",\n  \"email\": \"juancarlos@example.com\",\n  \"password\": \"NuevoPass456!\"\n}"
                    )
                )
            )
            @RequestBody Usuario usuario) {
        if (!repository.existsById(id)) {
            return "Error: Usuario no encontrado";
        }
        usuario.setId(id);
        repository.save(usuario);
        return "Usuario actualizado";
    }
    
    @Operation(
        summary = "Eliminar usuario",
        description = "Elimina permanentemente un usuario del sistema mediante su ID. Esta operación no se puede deshacer."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Usuario eliminado exitosamente del sistema",
            content = @Content(
                mediaType = "text/plain",
                examples = @ExampleObject(
                    name = "Eliminación exitosa",
                    value = "Usuario eliminado"
                )
            )
        ),
        @ApiResponse(
            responseCode = "404", 
            description = "Usuario no encontrado - El ID no existe en el sistema"
        )
    })
    @DeleteMapping("/{id}")
    public String eliminar(
            @Parameter(
                description = "ID del usuario a eliminar", 
                required = true, 
                example = "1"
            )
            @PathVariable Long id) {
        repository.deleteById(id);
        return "Usuario eliminado";
    }
}