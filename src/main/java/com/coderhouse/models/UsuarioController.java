package com.coderhouse.models;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {
    
    @Autowired
    private UsuarioRepository repository;
    

    @PostMapping
    public String registrar(@RequestBody Usuario usuario) {
        if (repository.existsByEmail(usuario.getEmail())) {
            return "Error: El email ya existe";
        }
        repository.save(usuario);
        return "Usuario registrado exitosamente";
    }
    
   
    @GetMapping
    public List<Usuario> listar() {
        return repository.findAll();
    }
    
   
    @GetMapping("/{id}")
    public Usuario obtener(@PathVariable Long id) {
        return repository.findById(id).orElse(null);
    }
    
    
    @PutMapping("/{id}")
    public String actualizar(@PathVariable Long id, @RequestBody Usuario usuario) {
        if (!repository.existsById(id)) {
            return "Error: Usuario no encontrado";
        }
        usuario.setId(id);
        repository.save(usuario);
        return "Usuario actualizado";
    }
    
    @DeleteMapping("/{id}")
    public String eliminar(@PathVariable Long id) {
        repository.deleteById(id);
        return "Usuario eliminado";
    }
}
