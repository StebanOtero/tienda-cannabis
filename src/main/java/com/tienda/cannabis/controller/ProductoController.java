package com.tienda.cannabis.controller;

import com.tienda.cannabis.dto.ProductoDetalleDto;
import com.tienda.cannabis.dto.ProductoResumenDto;
import com.tienda.cannabis.service.ProductoService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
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
}
