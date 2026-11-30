package com.tienda.cannabis.dto;

public record CategoriaDto(
        Integer id,
        String nombre,
        String descripcion,
        long cantidadProductos
) {}