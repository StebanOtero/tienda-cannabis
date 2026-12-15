package com.tienda.cannabis.controller;

import com.tienda.cannabis.service.ProductoService;
import java.math.BigDecimal;

import com.tienda.cannabis.dto.*;
import com.tienda.cannabis.model.*;
import com.tienda.cannabis.repository.*;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.AdditionalAnswers.returnsFirstArg;

@ExtendWith(MockitoExtension.class)
class ProductoControllerTest {
    @Mock ProductoRepository productos;
    @Mock CategoriaRepository categorias;
    private ProductoController controlador;
    private final Categoria categoria = new Categoria();
    private final Producto producto = new Producto();
    private final ProductoRequestDto datos = new ProductoRequestDto(7, "  Nuevo ", "indoor",
            "hibrida", BigDecimal.ZERO, BigDecimal.ONE, "Descripción", "Suave",
            null, 1, BigDecimal.TEN, 5, null);

    @BeforeEach
    void configurar() {
        controlador = new ProductoController(new ProductoService(productos, categorias));
        categoria.setNombre("Muestras");
        producto.setId(2);
        producto.setNombre("Original");
        producto.setCategoria(categoria);
        producto.setActivo(true);
    }

    @Test
    void listarOrdenaActivos() {
        Producto otro = new Producto();
        otro.setNombre("Azul");
        otro.setCategoria(categoria);
        when(productos.findByActivoTrue()).thenReturn(List.of(producto, otro));
        assertEquals(List.of("Azul", "Original"),
                controlador.listar().stream().map(ProductoResumenDto::nombre).toList());
    }

    @Test
    void obtenerIncluyeCategoria() {
        when(productos.findByIdAndActivoTrue(2)).thenReturn(Optional.of(producto));
        assertEquals("Muestras", controlador.obtener(2).categoria());
    }

    @Test
    void obtenerSinResultadoDevuelve404() {
        var error = assertThrows(ResponseStatusException.class, () -> controlador.obtener(9));
        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
    }

    @Test
    void crearActivaProducto() {
        when(categorias.findById(7)).thenReturn(Optional.of(categoria));
        when(productos.save(any(Producto.class))).thenAnswer(returnsFirstArg());
        var creado = controlador.crear(datos);
        assertEquals("Nuevo", creado.nombre());
        assertEquals(BigDecimal.TEN, creado.precio());
        assertEquals(5, creado.stock());
        verify(productos).save(argThat(p -> Boolean.TRUE.equals(p.getActivo())));
    }

    @Test
    void crearRechazaDuplicado() {
        when(productos.existsByNombreIgnoreCase("Nuevo")).thenReturn(true);
        var error = assertThrows(ResponseStatusException.class, () -> controlador.crear(datos));
        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verify(productos, never()).save(any());
    }

    @Test
    void crearSinCategoriaDevuelve400() {
        var error = assertThrows(ResponseStatusException.class, () -> controlador.crear(datos));
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verify(productos, never()).save(any());
    }

    @Test
    void actualizarProducto() {
        when(productos.findByIdAndActivoTrue(2)).thenReturn(Optional.of(producto));
        when(categorias.findById(7)).thenReturn(Optional.of(categoria));
        when(productos.save(producto)).thenAnswer(returnsFirstArg());
        var editado = controlador.actualizar(2, datos);
        assertEquals(2, editado.id());
        assertEquals("Nuevo", editado.nombre());
    }

    @Test
    void desactivarConservaRegistro() {
        when(productos.findByIdAndActivoTrue(2)).thenReturn(Optional.of(producto));
        controlador.desactivar(2);
        assertFalse(producto.getActivo());
        verify(productos).save(producto);
        verify(productos, never()).delete(any());
    }
}