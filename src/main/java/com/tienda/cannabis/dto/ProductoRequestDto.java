package com.tienda.cannabis.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ProductoRequestDto(

        @NotNull(message = "es obligatoria")
        @Positive(message = "debe ser un número positivo")
        Integer categoriaId,

        @NotBlank(message = "es obligatorio")
        @Size(min = 2, max = 100, message = "debe tener entre 2 y 100 caracteres")
        String nombre,

        @NotBlank(message = "es obligatorio")
        @Pattern(regexp = "indoor|invernadero|invernadero_vidrio|outdoor",
                message = "debe ser indoor, invernadero, invernadero_vidrio u outdoor")
        String tipoCultivo,

        @NotBlank(message = "es obligatoria")
        @Pattern(regexp = "indica|sativa|hibrida",
                message = "debe ser indica, sativa o hibrida")
        String genetica,

        @NotNull(message = "es obligatorio")
        @DecimalMin(value = "0.0", message = "no puede ser menor que 0")
        @DecimalMax(value = "100.0", message = "no puede ser mayor que 100")
        BigDecimal thcPct,

        @NotNull(message = "es obligatorio")
        @DecimalMin(value = "0.0", message = "no puede ser menor que 0")
        @DecimalMax(value = "100.0", message = "no puede ser mayor que 100")
        BigDecimal cbdPct,

        String descripcion,
        String aroma,
        String cultivo,

        @NotNull(message = "es obligatorio")
        @Positive(message = "debe ser mayor que 0")
        Integer gramos,

        @NotNull(message = "es obligatorio")
        @DecimalMin(value = "0.0", message = "no puede ser negativo")
        BigDecimal precio,

        @NotNull(message = "es obligatorio")
        @Min(value = 0, message = "no puede ser negativo")
        Integer stock,

        String imagenUrl
) {}