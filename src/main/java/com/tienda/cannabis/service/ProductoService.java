package com.tienda.cannabis.service;

import com.tienda.cannabis.dto.ProductoDetalleDto;
import com.tienda.cannabis.dto.ProductoRequestDto;
import com.tienda.cannabis.dto.ProductoResumenDto;
import com.tienda.cannabis.model.Categoria;
import com.tienda.cannabis.model.Producto;
import com.tienda.cannabis.repository.CategoriaRepository;
import com.tienda.cannabis.repository.ProductoRepository;
import java.text.Collator;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProductoService {

    private static final Collator ORDEN_ES = Collator.getInstance(Locale.forLanguageTag("es"));

    private final ProductoRepository repositorio;
    private final CategoriaRepository categorias;

    public ProductoService(ProductoRepository repositorio, CategoriaRepository categorias) {
        this.repositorio = repositorio;
        this.categorias = categorias;
    }

    public List<ProductoResumenDto> listar() {
        return repositorio.findByActivoTrue().stream()
                .sorted(Comparator.comparing(Producto::getNombre, ORDEN_ES))
                .map(this::aResumen)
                .toList();
    }

    public ProductoDetalleDto obtener(Integer id) {
        Producto producto = repositorio.findByIdAndActivoTrue(id)
                .orElseThrow(this::noEncontrado);
        return aDetalle(producto);
    }

    @Transactional
    public ProductoDetalleDto crear(ProductoRequestDto datos) {
        String nombre = datos.nombre().trim();
        if (repositorio.existsByNombreIgnoreCase(nombre)) {
            throw nombreRepetido();
        }
        Categoria categoria = buscarCategoria(datos.categoriaId());

        Producto producto = new Producto();
        producto.setActivo(true);
        copiarDatos(producto, datos, categoria);
        return aDetalle(repositorio.save(producto));
    }

    @Transactional
    public ProductoDetalleDto actualizar(Integer id, ProductoRequestDto datos) {
        Producto producto = repositorio.findByIdAndActivoTrue(id)
                .orElseThrow(this::noEncontrado);

        String nombre = datos.nombre().trim();
        if (repositorio.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw nombreRepetido();
        }
        Categoria categoria = buscarCategoria(datos.categoriaId());

        copiarDatos(producto, datos, categoria);
        return aDetalle(repositorio.save(producto));
    }

    @Transactional
    public void desactivar(Integer id) {
        Producto producto = repositorio.findByIdAndActivoTrue(id)
                .orElseThrow(this::noEncontrado);
        producto.setActivo(false);
        repositorio.save(producto);
    }

    // ---------- Métodos de apoyo ----------

    private Categoria buscarCategoria(Integer categoriaId) {
        return categorias.findById(categoriaId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "La categoría indicada no existe"));
    }

    private ResponseStatusException noEncontrado() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado");
    }

    private ResponseStatusException nombreRepetido() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un producto con ese nombre");
    }

    private void copiarDatos(Producto p, ProductoRequestDto d, Categoria categoria) {
        p.setCategoria(categoria);
        p.setNombre(d.nombre().trim());
        p.setTipoCultivo(d.tipoCultivo());
        p.setGenetica(d.genetica());
        p.setThcPct(d.thcPct());
        p.setCbdPct(d.cbdPct());
        p.setDescripcion(d.descripcion());
        p.setAroma(d.aroma());
        p.setCultivo(d.cultivo());
        p.setGramos(d.gramos());
        p.setPrecio(d.precio());
        p.setStock(d.stock());
        p.setImagenUrl(d.imagenUrl());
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