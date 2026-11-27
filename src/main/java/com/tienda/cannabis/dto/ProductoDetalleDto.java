package com.tienda.cannabis.dto;

import java.math.BigDecimal;

public record ProductoDetalleDto(
        Integer id,
        String nombre,
        String tipoCultivo,
        String genetica,
        BigDecimal thcPct,
        BigDecimal cbdPct,
        String descripcion,
        String aroma,
        String cultivo,
        Integer gramos,
        BigDecimal precio,
        Integer stock,
        String imagenUrl,
        String categoria
) {}
