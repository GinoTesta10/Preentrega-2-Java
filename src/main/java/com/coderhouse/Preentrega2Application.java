package com.coderhouse;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Preentrega2Application {
    public static void main(String[] args) {
        SpringApplication.run(Preentrega2Application.class, args);
        System.out.println("Aplicación iniciada en http://localhost:8085");
        System.out.println("Base de datos: MySQL en localhost:3306/registro_usuarios");
    }
}