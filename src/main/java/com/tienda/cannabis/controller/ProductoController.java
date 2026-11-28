package com.tienda.cannabis.controller;

import com.tienda.cannabis.dto.ProductoDetalleDto;
import com.tienda.cannabis.dto.ProductoRequestDto;
import com.tienda.cannabis.dto.ProductoResumenDto;
import com.tienda.cannabis.service.ProductoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/productos")
public class ProductoController {

    private final ProductoService servicio;

    public ProductoController(ProductoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<ProductoResumenDto> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    public ProductoDetalleDto obtener(@PathVariable Integer id) {
        return servicio.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductoDetalleDto crear(@Valid @RequestBody ProductoRequestDto datos) {
        return servicio.crear(datos);
    }

    @PutMapping("/{id}")
    public ProductoDetalleDto actualizar(@PathVariable Integer id,
                                         @Valid @RequestBody ProductoRequestDto datos) {
        return servicio.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desactivar(@PathVariable Integer id) {
        servicio.desactivar(id);
    }
}