package com.example.alumnos.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThan;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.ApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AlumnoControllerIntegrationTest {

    private static final String BASE = "/api/alumnos";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ApplicationContext context;

    @Test
    void listarAlumnosDevuelve200ConListaInicial() throws Exception {
        mockMvc.perform(get(BASE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(5));
    }

    @Test
    void obtenerAlumnoExistenteDevuelve200() throws Exception {
        mockMvc.perform(get(BASE + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Juan"))
                .andExpect(jsonPath("$.email").value("juan.perez@duocuc.cl"));
    }

    @Test
    void obtenerAlumnoInexistenteDevuelve404() throws Exception {
        mockMvc.perform(get(BASE + "/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Alumno con id 9999 no encontrado"));
    }

    @Test
    void crearAlumnoValidoDevuelve201ConLocation() throws Exception {
        mockMvc.perform(post(BASE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Pedro",
                                  "apellido": "Silva",
                                  "email": "pedro.silva@duocuc.cl",
                                  "codigo": "psilva"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString(BASE + "/")))
                .andExpect(jsonPath("$.id").value(greaterThan(5)))
                .andExpect(jsonPath("$.nombre").value("Pedro"))
                .andExpect(jsonPath("$.email").value("pedro.silva@duocuc.cl"))
                .andExpect(jsonPath("$.codigo").value("psilva"));
    }

    @Test
    void crearAlumnoConNombreVacioDevuelve400() throws Exception {
        mockMvc.perform(post(BASE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "",
                                  "apellido": "Silva",
                                  "email": "pedro.silva@duocuc.cl",
                                  "codigo": "psilva"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("nombre")));
    }

    @Test
    void crearAlumnoConEmailInvalidoDevuelve400() throws Exception {
        mockMvc.perform(post(BASE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Pedro",
                                  "apellido": "Silva",
                                  "email": "email-invalido",
                                  "codigo": "psilva"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("email")));
    }

    @Test
    void crearAlumnoConEmailDuplicadoDevuelve409() throws Exception {
        mockMvc.perform(post(BASE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Pedro",
                                  "apellido": "Silva",
                                  "email": "juan.perez@duocuc.cl",
                                  "codigo": "psilva"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value(containsString("email")));
    }

    @Test
    void crearAlumnoConCodigoDuplicadoDevuelve409() throws Exception {
        mockMvc.perform(post(BASE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Pedro",
                                  "apellido": "Silva",
                                  "email": "pedro.silva@duocuc.cl",
                                  "codigo": "jperez"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value(containsString("codigo")));
    }

    @Test
    void actualizarAlumnoExistenteDevuelve200() throws Exception {
        mockMvc.perform(put(BASE + "/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Juan Carlos",
                                  "apellido": "Perez",
                                  "email": "juan.perez@duocuc.cl",
                                  "codigo": "jperez"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Juan Carlos"));
    }

    @Test
    void actualizarAlumnoConEmailYaUsadoPorOtroDevuelve409() throws Exception {
        mockMvc.perform(put(BASE + "/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Maria",
                                  "apellido": "Gonzalez",
                                  "email": "juan.perez@duocuc.cl",
                                  "codigo": "mgonzalez"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value(containsString("email")));
    }

    @Test
    void actualizarAlumnoInexistenteDevuelve404() throws Exception {
        mockMvc.perform(put(BASE + "/9999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Pedro",
                                  "apellido": "Silva",
                                  "email": "pedro.silva@duocuc.cl",
                                  "codigo": "psilva"
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void eliminarAlumnoExistenteDevuelve204() throws Exception {
        mockMvc.perform(delete(BASE + "/5"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(BASE + "/5"))
                .andExpect(status().isNotFound());
    }

    @Test
    void eliminarAlumnoInexistenteDevuelve404() throws Exception {
        mockMvc.perform(delete(BASE + "/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void raizDevuelveInformacionDelServicio() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.service").value("alumnos-service"))
                .andExpect(jsonPath("$.openapi").value("/openapi.yaml"))
                .andExpect(jsonPath("$.swagger").value("/swagger-ui/index.html"))
                .andExpect(jsonPath("$.redoc").value("/redoc"));
    }

    @Test
    void openapiYamlSeSirveComoRecurso() throws Exception {
        mockMvc.perform(get("/openapi.yaml"))
                .andExpect(status().isOk())
                .andExpect(result -> assertThat(result.getResponse().getContentAsString())
                        .contains("openapi: 3.0.1"));
    }

    @Test
    void redocSeSirveComoPagina() throws Exception {
        mockMvc.perform(get("/redoc"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML))
                .andExpect(content().string(containsString("<redoc")));
    }

    @Test
    void swaggerUiSeSirveComoPagina() throws Exception {
        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());
    }

    @Test
    void h2ConsoleEstaRegistradoComoServlet() {
        Map<String, ServletRegistrationBean> beans = context.getBeansOfType(ServletRegistrationBean.class);
        assertThat(beans).isNotEmpty();
        assertThat(beans.values())
                .anyMatch(b -> b.getUrlMappings().contains("/h2-console/*"));
    }
}