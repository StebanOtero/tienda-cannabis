package com.tienda.cannabis.repository;

import com.tienda.cannabis.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Integer> {
}