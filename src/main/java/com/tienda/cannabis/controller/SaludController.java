package com.tienda.cannabis.controller;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Map;
import javax.sql.DataSource;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SaludController {

    private final DataSource dataSource;

    public SaludController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @GetMapping("/salud")
    public Map<String, Object> salud() throws SQLException {
        try (Connection conexion = dataSource.getConnection();
             Statement consulta = conexion.createStatement();
             ResultSet resultado = consulta.executeQuery("SELECT NOW()")) {
            resultado.next();
            return Map.of("ok", true, "horaBaseDeDatos", resultado.getString(1));
        }
    }
}
