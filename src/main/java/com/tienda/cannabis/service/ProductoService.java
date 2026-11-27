package com.tienda.cannabis.service;

import com.tienda.cannabis.dto.ProductoDetalleDto;
import com.tienda.cannabis.dto.ProductoResumenDto;
import com.tienda.cannabis.model.Producto;
import com.tienda.cannabis.repository.ProductoRepository;
import java.text.Collator;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProductoService {

    private static final Collator ORDEN_ES = Collator.getInstance(Locale.forLanguageTag("es"));

    private final ProductoRepository repositorio;

    public ProductoService(ProductoRepository repositorio) {
        this.repositorio = repositorio;
    }

    public List<ProductoResumenDto> listar() {
        return repositorio.findByActivoTrue().stream()
                .sorted(Comparator.comparing(Producto::getNombre, ORDEN_ES))
                .map(this::aResumen)
                .toList();
    }

    public ProductoDetalleDto obtener(Integer id) {
        Producto producto = repositorio.findByIdAndActivoTrue(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Producto no encontrado"));
        return aDetalle(producto);
    }

    private ProductoResumenDto aResumen(Producto p) {
        return new ProductoResumenDto(
                p.getId(), p.getNombre(), p.getTipoCultivo(), p.getGenetica(),
                p.getThcPct(), p.getCbdPct(), p.getGramos(), p.getPrecio(),
                p.getStock(), p.getImagenUrl(), p.getCategoria().getNombre());
    }

    private ProductoDetalleDto aDetalle(Producto p) {
        return new ProductoDetalleDto(
                p.getId(), p.getNombre(), p.getTipoCultivo(), p.getGenetica(),
                p.getThcPct(), p.getCbdPct(), p.getDescripcion(), p.getAroma(),
                p.getCultivo(), p.getGramos(), p.getPrecio(), p.getStock(),
                p.getImagenUrl(), p.getCategoria().getNombre());
    }
}
