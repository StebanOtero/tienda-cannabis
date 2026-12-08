const tablaProductos = document.getElementById("tabla-productos");
const tablaCategorias = document.getElementById("tabla-categorias");
const buscarProducto = document.getElementById("buscar-producto");

const dialogoProducto = document.getElementById("dialogo-producto");
const formProducto = document.getElementById("form-producto");
const tituloProducto = document.getElementById("titulo-producto");
const erroresProducto = document.getElementById("errores-producto");

const dialogoCategoria = document.getElementById("dialogo-categoria");
const formCategoria = document.getElementById("form-categoria");
const tituloCategoria = document.getElementById("titulo-categoria");
const erroresCategoria = document.getElementById("errores-categoria");

let productos = [];
let categorias = [];
let productoEditando = null;   // id del producto que se edita, o null si es nuevo
let categoriaEditando = null;  // id de la categoría que se edita, o null si es nueva

const numeroONulo = (valor) => (valor === "" ? null : Number(valor));
const textoONulo = (valor) => (valor.trim() === "" ? null : valor.trim());

function mostrarErrores(contenedor, mensajes) {
    contenedor.innerHTML = `<ul>${mensajes.map((m) => `<li>${escapar(m)}</li>`).join("")}</ul>`;
    contenedor.hidden = false;
}
function ocultarErrores(contenedor) {
    contenedor.hidden = true;
    contenedor.innerHTML = "";
}
async function cargarTodo() {
    try {
        [categorias, productos] = await Promise.all([api("/categorias"), api("/productos")]);
        llenarSelectCategorias();
        pintarProductos();
        pintarCategorias();
    } catch (error) {
        avisar(error.message, "error");
    }
}

function llenarSelectCategorias() {
    formProducto.elements.categoriaId.innerHTML =
        `<option value="">Selecciona…</option>` +
        categorias.map((c) => `<option value="${c.id}">${escapar(c.nombre)}</option>`).join("");
}

function pintarProductos() {
    const texto = normalizar(buscarProducto.value.trim());
    const lista = productos.filter((p) => !texto || normalizar(p.nombre).includes(texto));

    if (!lista.length) {
        tablaProductos.innerHTML = `<tr><td class="vacio" colspan="9">No hay productos para mostrar.</td></tr>`;
        return;
    }
    tablaProductos.innerHTML = lista.map(filaProducto).join("");
}

function filaProducto(p) {
    return `
    <tr>
      <td>${escapar(p.nombre)}</td>
      <td>${escapar(p.categoria)}</td>
      <td>${escapar(ETIQUETAS_CULTIVO[p.tipoCultivo] ?? p.tipoCultivo)}</td>
      <td>${escapar(ETIQUETAS_GENETICA[p.genetica] ?? p.genetica)}</td>
      <td>${porcentaje(p.cbdPct)}</td>
      <td>${porcentaje(p.thcPct)}</td>
      <td>${moneda.format(p.precio)}</td>
      <td>${p.stock}</td>
      <td>
        <div class="acciones-fila">
          <button class="boton secundario pequeno" data-accion="editar-producto" data-id="${p.id}">Editar</button>
          <button class="boton peligro pequeno" data-accion="eliminar-producto"
                  data-id="${p.id}" data-nombre="${escapar(p.nombre)}">Eliminar</button>
        </div>
      </td>
    </tr>`;
}

// La lista solo trae un resumen: para editar pedimos la ficha completa
async function editarProducto(id) {
    try {
        const producto = await api(`/productos/${id}`);
        abrirFormularioProducto(producto);
    } catch (error) {
        avisar(error.message, "error");
    }
}

function abrirFormularioProducto(p = null) {
    productoEditando = p ? p.id : null;
    formProducto.reset();
    ocultarErrores(erroresProducto);
    tituloProducto.textContent = p ? "Editar producto" : "Nuevo producto";

    if (p) {
        // La ficha trae el nombre de la categoría; buscamos su id en la lista de categorías
        const categoria = categorias.find((c) => c.nombre === p.categoria);
        const valores = {
            categoriaId: categoria ? categoria.id : "",
            nombre: p.nombre,
            tipoCultivo: p.tipoCultivo,
            genetica: p.genetica,
            thcPct: p.thcPct,
            cbdPct: p.cbdPct,
            gramos: p.gramos,
            precio: p.precio,
            stock: p.stock,
            imagenUrl: p.imagenUrl ?? "",
            descripcion: p.descripcion ?? "",
            aroma: p.aroma ?? "",
            cultivo: p.cultivo ?? "",
        };
        for (const [campo, valor] of Object.entries(valores)) {
            formProducto.elements[campo].value = valor;
        }
    }
    dialogoProducto.showModal();
}

formProducto.addEventListener("submit", async (evento) => {
    evento.preventDefault();

    const f = formProducto.elements;
    const datos = {
        categoriaId: numeroONulo(f.categoriaId.value),
        nombre: f.nombre.value.trim(),
        tipoCultivo: f.tipoCultivo.value,
        genetica: f.genetica.value,
        thcPct: numeroONulo(f.thcPct.value),
        cbdPct: numeroONulo(f.cbdPct.value),
        descripcion: textoONulo(f.descripcion.value),
        aroma: textoONulo(f.aroma.value),
        cultivo: textoONulo(f.cultivo.value),
        gramos: numeroONulo(f.gramos.value),
        precio: numeroONulo(f.precio.value),
        stock: numeroONulo(f.stock.value),
        imagenUrl: textoONulo(f.imagenUrl.value),
    };

    const editando = productoEditando !== null;
    try {
        await api(editando ? `/productos/${productoEditando}` : "/productos", {
            method: editando ? "PUT" : "POST",
            body: JSON.stringify(datos),
        });
        dialogoProducto.close();
        avisar(editando ? "Producto actualizado" : "Producto creado");
        await cargarTodo();
    } catch (error) {
        mostrarErrores(erroresProducto, error.mensajes ?? [error.message]);
    }
});

async function eliminarProducto(id, nombre) {
    const mensaje = `¿Quitar "${nombre}" del catálogo?\nSe desactiva y deja de mostrarse, pero se conserva en la base de datos.`;
    if (!confirm(mensaje)) return;
    try {
        await api(`/productos/${id}`, { method: "DELETE" });
        avisar("Producto eliminado del catálogo");
        await cargarTodo();
    } catch (error) {
        avisar(error.message, "error");
    }
}

tablaProductos.addEventListener("click", (evento) => {
    const boton = evento.target.closest("button[data-accion]");
    if (!boton) return;
    const id = Number(boton.dataset.id);
    if (boton.dataset.accion === "editar-producto") editarProducto(id);
    if (boton.dataset.accion === "eliminar-producto") eliminarProducto(id, boton.dataset.nombre);
});

buscarProducto.addEventListener("input", pintarProductos);
document.getElementById("nuevo-producto").addEventListener("click", () => abrirFormularioProducto());

function pintarCategorias() {
    if (!categorias.length) {
        tablaCategorias.innerHTML = `<tr><td class="vacio" colspan="4">No hay categorías todavía.</td></tr>`;
        return;
    }
    tablaCategorias.innerHTML = categorias.map((c) => `
    <tr>
      <td>${escapar(c.nombre)}</td>
      <td class="descripcion">${escapar(c.descripcion ?? "")}</td>
      <td>${c.cantidadProductos}</td>
      <td>
        <div class="acciones-fila">
          <button class="boton secundario pequeno" data-accion="editar-categoria" data-id="${c.id}">Editar</button>
          <button class="boton peligro pequeno" data-accion="eliminar-categoria"
                  data-id="${c.id}" data-nombre="${escapar(c.nombre)}">Eliminar</button>
        </div>
      </td>
    </tr>`).join("");
}

function abrirFormularioCategoria(c = null) {
    categoriaEditando = c ? c.id : null;
    formCategoria.reset();
    ocultarErrores(erroresCategoria);
    tituloCategoria.textContent = c ? "Editar categoría" : "Nueva categoría";
    if (c) {
        formCategoria.elements.nombre.value = c.nombre;
        formCategoria.elements.descripcion.value = c.descripcion ?? "";
    }
    dialogoCategoria.showModal();
}

formCategoria.addEventListener("submit", async (evento) => {
    evento.preventDefault();

    const datos = {
        nombre: formCategoria.elements.nombre.value.trim(),
        descripcion: textoONulo(formCategoria.elements.descripcion.value),
    };

    const editando = categoriaEditando !== null;
    try {
        await api(editando ? `/categorias/${categoriaEditando}` : "/categorias", {
            method: editando ? "PUT" : "POST",
            body: JSON.stringify(datos),
        });
        dialogoCategoria.close();
        avisar(editando ? "Categoría actualizada" : "Categoría creada");
        await cargarTodo();
    } catch (error) {
        mostrarErrores(erroresCategoria, error.mensajes ?? [error.message]);
    }
});

async function eliminarCategoria(id, nombre) {
    if (!confirm(`¿Eliminar la categoría "${nombre}"? Esta acción no se puede deshacer.`)) return;
    try {
        await api(`/categorias/${id}`, { method: "DELETE" });
        avisar("Categoría eliminada");
        await cargarTodo();
    } catch (error) {
        avisar(error.message, "error"); // aquí aparece el mensaje de la regla de integridad
    }
}

tablaCategorias.addEventListener("click", (evento) => {
    const boton = evento.target.closest("button[data-accion]");
    if (!boton) return;
    const id = Number(boton.dataset.id);
    if (boton.dataset.accion === "editar-categoria") {
        abrirFormularioCategoria(categorias.find((c) => c.id === id));
    }
    if (boton.dataset.accion === "eliminar-categoria") eliminarCategoria(id, boton.dataset.nombre);
});

document.getElementById("nueva-categoria").addEventListener("click", () => abrirFormularioCategoria());

document.querySelectorAll(".pestana").forEach((boton) => {
    boton.addEventListener("click", () => {
        document.querySelectorAll(".pestana").forEach((b) => b.classList.toggle("activa", b === boton));
        document.getElementById("vista-productos").hidden = boton.dataset.vista !== "productos";
        document.getElementById("vista-categorias").hidden = boton.dataset.vista !== "categorias";
    });
});

cargarTodo();