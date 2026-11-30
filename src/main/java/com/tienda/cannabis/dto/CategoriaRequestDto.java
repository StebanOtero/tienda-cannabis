package com.tienda.cannabis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaRequestDto(

        @NotBlank(message = "es obligatorio")
        @Size(min = 2, max = 80, message = "debe tener entre 2 y 80 caracteres")
        String nombre,

        @Size(max = 500, message = "no puede superar los 500 caracteres")
        String descripcion
) {}