package com.example.alumnos.presentation.controller;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * Expone Redoc en "/redoc". La pagina redoc.html es un documento
 * estatico que carga la especificacion desde /openapi.yaml.
 * La especificacion OpenAPI es la unica fuente de verdad.
 */
@Controller
public class RedocController {

    @GetMapping(value = "/redoc", produces = MediaType.TEXT_HTML_VALUE)
    @ResponseBody
    public Resource redoc() {
        return new ClassPathResource("static/redoc.html");
    }
}