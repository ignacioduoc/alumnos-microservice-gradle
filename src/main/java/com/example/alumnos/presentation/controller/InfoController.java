package com.example.alumnos.presentation.controller;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Entrega informacion basica del microservicio en la raiz "/".
 * No es una interfaz grafica: responde JSON de descubrimiento.
 */
@RestController
public class InfoController {

    @GetMapping("/")
    public Map<String, String> info() {
        Map<String, String> info = new LinkedHashMap<>();
        info.put("service", "alumnos-service");
        info.put("version", "1.0.0");
        info.put("description", "Microservicio REST para gestion de alumnos");
        info.put("swagger", "/swagger-ui/index.html");
        info.put("openapi", "/openapi.yaml");
        info.put("redoc", "/redoc");
        return info;
    }
}