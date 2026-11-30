package com.tienda.cannabis.service;

import com.tienda.cannabis.dto.CategoriaDto;
import com.tienda.cannabis.dto.CategoriaRequestDto;
import com.tienda.cannabis.model.Categoria;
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
public class CategoriaService {

    private static final Collator ORDEN_ES = Collator.getInstance(Locale.forLanguageTag("es"));

    private final CategoriaRepository categorias;
    private final ProductoRepository productos;

    public CategoriaService(CategoriaRepository categorias, ProductoRepository productos) {
        this.categorias = categorias;
        this.productos = productos;
    }

    public List<CategoriaDto> listar() {
        return categorias.findAll().stream()
                .sorted(Comparator.comparing(Categoria::getNombre, ORDEN_ES))
                .map(this::aDto)
                .toList();
    }

    public CategoriaDto obtener(Integer id) {
        return aDto(buscar(id));
    }

    @Transactional
    public CategoriaDto crear(CategoriaRequestDto datos) {
        String nombre = datos.nombre().trim();
        if (categorias.existsByNombreIgnoreCase(nombre)) {
            throw nombreRepetido();
        }
        Categoria categoria = new Categoria();
        copiarDatos(categoria, datos);
        return aDto(categorias.save(categoria));
    }

    @Transactional
    public CategoriaDto actualizar(Integer id, CategoriaRequestDto datos) {
        Categoria categoria = buscar(id);
        String nombre = datos.nombre().trim();
        if (categorias.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw nombreRepetido();
        }
        copiarDatos(categoria, datos);
        return aDto(categorias.save(categoria));
    }

    @Transactional
    public void eliminar(Integer id) {
        Categoria categoria = buscar(id);
        long asociados = productos.countByCategoriaId(id);
        if (asociados > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede eliminar: la categoría tiene " + asociados + " producto(s) asociado(s)");
        }
        categorias.delete(categoria);
    }

    // ---------- Métodos de apoyo ----------

    private Categoria buscar(Integer id) {
        return categorias.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Categoría no encontrada"));
    }

    private ResponseStatusException nombreRepetido() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una categoría con ese nombre");
    }

    private void copiarDatos(Categoria c, CategoriaRequestDto d) {
        c.setNombre(d.nombre().trim());
        c.setDescripcion(d.descripcion());
    }

    private CategoriaDto aDto(Categoria c) {
        return new CategoriaDto(c.getId(), c.getNombre(), c.getDescripcion(),
                productos.countByCategoriaId(c.getId()));
    }
}
