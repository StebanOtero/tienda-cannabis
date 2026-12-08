const rejilla = document.getElementById("rejilla");
const estado = document.getElementById("estado");
const buscador = document.getElementById("buscador");
const filtroCultivo = document.getElementById("filtro-cultivo");
const filtroGenetica = document.getElementById("filtro-genetica");
const orden = document.getElementById("orden");
const detalle = document.getElementById("detalle");

let productos = []; // todos los productos que devuelve la API

// ---------- Carga inicial ----------
async function cargar() {
    try {
        productos = await api("/productos");
        pintar();
    } catch (error) {
        estado.textContent = "No se pudo cargar el catálogo. Comprueba que el servidor esté encendido.";
    }
}

// ---------- Filtros y orden (se hacen en el navegador) ----------
function filtrados() {
    const texto = normalizar(buscador.value.trim());

    const lista = productos.filter((p) =>
        (!texto || normalizar(p.nombre).includes(texto)) &&
        (!filtroCultivo.value || p.tipoCultivo === filtroCultivo.value) &&
        (!filtroGenetica.value || p.genetica === filtroGenetica.value)
    );

    // Por defecto la API ya entrega la lista ordenada por nombre
    if (orden.value === "precio-asc") lista.sort((a, b) => a.precio - b.precio);
    if (orden.value === "precio-desc") lista.sort((a, b) => b.precio - a.precio);
    if (orden.value === "cbd-desc") lista.sort((a, b) => b.cbdPct - a.cbdPct);

    return lista;
}

// ---------- Dibujar tarjetas ----------
function pintar() {
    const lista = filtrados();
    estado.textContent = lista.length
        ? `${lista.length} producto(s)`
        : "No hay productos que coincidan con tu búsqueda.";
    rejilla.innerHTML = lista.map(tarjeta).join("");
}

function tarjeta(p) {
    const foto = p.imagenUrl
        ? `<img src="${escapar(p.imagenUrl)}" alt="${escapar(p.nombre)}" loading="lazy"
            onerror="this.style.display='none'">`
        : "";

    return `
    <article class="tarjeta" data-id="${p.id}" tabindex="0" role="button"
             aria-label="Ver detalle de ${escapar(p.nombre)}">
      <div class="foto">${foto}</div>
      <div class="tarjeta-cuerpo">
        <h3>${escapar(p.nombre)}</h3>
        <div class="chips">
          <span class="chip">${escapar(ETIQUETAS_CULTIVO[p.tipoCultivo] ?? p.tipoCultivo)}</span>
          <span class="chip">${escapar(ETIQUETAS_GENETICA[p.genetica] ?? p.genetica)}</span>
        </div>
        <p class="cannabinoides">CBD ${porcentaje(p.cbdPct)} · THC ${porcentaje(p.thcPct)}</p>
        <p class="precio">${moneda.format(p.precio)} <small>/ ${p.gramos} g</small></p>
      </div>
    </article>`;
}

// ---------- Ficha de detalle ----------
function disponibilidad(stock) {
    if (stock <= 0) return "Agotado";
    if (stock <= 10) return "Últimas unidades";
    return "Disponible";
}

// Barra proporcional a una escala de 0 a 30 %
const ancho = (valor) => Math.min((Number(valor) / 30) * 100, 100);

async function abrirDetalle(id) {
    try {
        const p = await api(`/productos/${id}`);
        const foto = p.imagenUrl
            ? `<img src="${escapar(p.imagenUrl)}" alt="${escapar(p.nombre)}" onerror="this.style.display='none'">`
            : "";

        detalle.innerHTML = `
      <button class="cerrar" data-cerrar aria-label="Cerrar">×</button>
      <div class="detalle">
        <div class="detalle-foto">${foto}</div>
        <div class="detalle-cuerpo">
          <p class="categoria">${escapar(p.categoria)}</p>
          <h2>${escapar(p.nombre)}</h2>
          <div class="chips">
            <span class="chip">${escapar(ETIQUETAS_CULTIVO[p.tipoCultivo] ?? p.tipoCultivo)}</span>
            <span class="chip">${escapar(ETIQUETAS_GENETICA[p.genetica] ?? p.genetica)}</span>
          </div>

          <div class="medidor">
            <div class="medidor-fila"><span>CBD</span>
              <div class="barra"><span style="width:${ancho(p.cbdPct)}%"></span></div>
              <span>${porcentaje(p.cbdPct)}</span></div>
            <div class="medidor-fila"><span>THC</span>
              <div class="barra"><span style="width:${ancho(p.thcPct)}%"></span></div>
              <span>${porcentaje(p.thcPct)}</span></div>
          </div>

          <dl class="datos">
            <div><dt>Presentación</dt><dd>${p.gramos} g</dd></div>
            <div><dt>Precio</dt><dd>${moneda.format(p.precio)}</dd></div>
            <div><dt>Estado</dt><dd>${disponibilidad(p.stock)}</dd></div>
          </dl>

          ${p.descripcion ? `<h4>Descripción</h4><p>${escapar(p.descripcion)}</p>` : ""}
          ${p.aroma ? `<h4>Aroma</h4><p>${escapar(p.aroma)}</p>` : ""}
          ${p.cultivo ? `<h4>Cultivo</h4><p>${escapar(p.cultivo)}</p>` : ""}

          <p class="advertencia">Solo para mayores de 18 años. Consumo responsable.
            Prototipo educativo sin ventas reales.</p>
        </div>
      </div>`;
        detalle.showModal();
    } catch (error) {
        avisar(error.message, "error");
    }
}

// ---------- Eventos ----------
[buscador, filtroCultivo, filtroGenetica, orden].forEach((el) =>
    el.addEventListener("input", pintar)
);

rejilla.addEventListener("click", (e) => {
    const tarjetaEl = e.target.closest(".tarjeta");
    if (tarjetaEl) abrirDetalle(tarjetaEl.dataset.id);
});
rejilla.addEventListener("keydown", (e) => {
    if (e.key !== "Enter") return;
    const tarjetaEl = e.target.closest(".tarjeta");
    if (tarjetaEl) abrirDetalle(tarjetaEl.dataset.id);
});

// ---------- Verificación de edad ----------
const dialogoEdad = document.getElementById("edad");

if (!sessionStorage.getItem("mayorDeEdad")) {
    dialogoEdad.showModal();
}
dialogoEdad.addEventListener("cancel", (e) => e.preventDefault()); // Esc no la cierra
document.getElementById("edad-si").addEventListener("click", () => {
    sessionStorage.setItem("mayorDeEdad", "si");
    dialogoEdad.close();
});
document.getElementById("edad-no").addEventListener("click", () => {
    document.body.innerHTML =
        "<p style='padding:3rem;text-align:center;color:#9aa6a0'>Este sitio es solo para mayores de 18 años.</p>";
});

cargar();