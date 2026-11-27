package com.tienda.cannabis.dto;

import java.math.BigDecimal;

public record ProductoResumenDto(
        Integer id,
        String nombre,
        String tipoCultivo,
        String genetica,
        BigDecimal thcPct,
        BigDecimal cbdPct,
        Integer gramos,
        BigDecimal precio,
        Integer stock,
        String imagenUrl,
        String categoria
) {}