package com.tienda.cannabis.controller;

import com.tienda.cannabis.dto.CategoriaDto;
import com.tienda.cannabis.dto.CategoriaRequestDto;
import com.tienda.cannabis.exception.ManejadorErrores;
import com.tienda.cannabis.service.CategoriaService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Simula peticiones HTTP para comprobar las respuestas y validaciones de categorías. */
@ExtendWith(MockitoExtension.class)
class CategoriaControllerTest {

    @Mock
    private CategoriaService servicio;
    private MockMvc mvc;

    private final CategoriaDto categoria = new CategoriaDto(7, "Macetas", "De barro", 3);

    @BeforeEach
    void configurar() {
        mvc = MockMvcBuilders.standaloneSetup(new CategoriaController(servicio))
                .setControllerAdvice(new ManejadorErrores()).build();
    }

    @Test
    void listarDevuelveLasCategorias() throws Exception {
        when(servicio.listar()).thenReturn(List.of(categoria));

        mvc.perform(get("/categorias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nombre").value("Macetas"));
    }

    @Test
    void listarSinCategoriasDevuelveUnArregloVacio() throws Exception {
        when(servicio.listar()).thenReturn(List.of());

        mvc.perform(get("/categorias"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void obtenerDevuelveLaCategoriaSolicitada() throws Exception {
        when(servicio.obtener(7)).thenReturn(categoria);

        mvc.perform(get("/categorias/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.nombre").value("Macetas"))
                .andExpect(jsonPath("$.descripcion").value("De barro"))
                .andExpect(jsonPath("$.cantidadProductos").value(3));
    }

    @Test
    void obtenerCategoriaInexistente() throws Exception {
        when(servicio.obtener(99)).thenThrow(
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoría no encontrada"));
        mvc.perform(get("/categorias/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Categoría no encontrada"));
    }

    @Test
    void crearRechazaJsonIncompleto() throws Exception {
        mvc.perform(post("/categorias").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.ok").value(false));
        verifyNoInteractions(servicio);
    }

    @Test
    void crearDevuelveLaNuevaCategoriaConEstado201() throws Exception {
        when(servicio.crear(new CategoriaRequestDto("Semillas", null)))
                .thenReturn(new CategoriaDto(8, "Semillas", null, 0));

        mvc.perform(post("/categorias").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Semillas"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(8))
                .andExpect(jsonPath("$.nombre").value("Semillas"));
    }

    @Test
    void actualizarEnviaElIdYLosDatosAlServicio() throws Exception {
        when(servicio.actualizar(7, new CategoriaRequestDto("Macetas", "De barro")))
                .thenReturn(categoria);

        mvc.perform(put("/categorias/7").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Macetas","descripcion":"De barro"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.descripcion").value("De barro"));
    }

    @Test
    void eliminarDevuelve204SinContenido() throws Exception {
        mvc.perform(delete("/categorias/7"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(servicio).eliminar(7);
    }

    @ParameterizedTest
    @ValueSource(strings = {"   ", "A"})
    void crearRechazaNombresEnBlancoOCortos(String nombre) throws Exception {
        mvc.perform(post("/categorias").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"%s"}
                                """.formatted(nombre)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(servicio);
    }

    @Test
    void actualizarRechazaDescripcionDeMasDe500Caracteres() throws Exception {
        mvc.perform(put("/categorias/7").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Macetas","descripcion":"%s"}
                                """.formatted("a".repeat(501))))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(servicio);
    }
}