// ---------- Comunicación con la API ----------
// Las rutas son relativas porque la página y la API están en el mismo servidor.
async function api(ruta, opciones = {}) {
    const respuesta = await fetch(ruta, {
        headers: { "Content-Type": "application/json" },
        ...opciones,
    });

    if (respuesta.status === 204) return null; // éxito sin contenido (DELETE)

    let cuerpo = null;
    try { cuerpo = await respuesta.json(); } catch { /* respuesta sin JSON */ }

    if (!respuesta.ok) {
        // Nuestra API devuelve "errores" (lista) o "error" (texto)
        const mensajes = cuerpo?.errores ?? [cuerpo?.error ?? "Ocurrió un error inesperado"];
        const error = new Error(mensajes.join("\n"));
        error.mensajes = mensajes;
        error.estado = respuesta.status;
        throw error;
    }
    return cuerpo;
}

// ---------- Formatos ----------
const moneda = new Intl.NumberFormat("es-UY", { style: "currency", currency: "UYU" });
const porcentaje = (n) => `${Number(n).toLocaleString("es-UY", { maximumFractionDigits: 2 })} %`;

const ETIQUETAS_CULTIVO = {
    indoor: "Indoor",
    invernadero: "Invernadero",
    invernadero_vidrio: "Invernadero de vidrio",
    outdoor: "Outdoor",
};
const ETIQUETAS_GENETICA = { indica: "Indica", sativa: "Sativa", hibrida: "Híbrida" };

// Quita mayúsculas y tildes, para que "melon" encuentre "Melón"
const normalizar = (texto) =>
    texto.toLowerCase().normalize("NFD").replace(/[\u0300-\u036f]/g, "");

// Convierte caracteres especiales para que los datos no se interpreten como HTML
function escapar(texto) {
    return String(texto ?? "")
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&#39;");
}

// ---------- Aviso emergente ----------
function avisar(mensaje, tipo = "ok") {
    const aviso = document.getElementById("aviso");
    aviso.textContent = mensaje;
    aviso.className = `aviso visible ${tipo === "error" ? "error" : ""}`;
    clearTimeout(avisar.temporizador);
    avisar.temporizador = setTimeout(() => { aviso.className = "aviso"; }, 3500);
}

// ---------- Cerrar ventanas ----------
document.addEventListener("click", (evento) => {
    // Botones con data-cerrar
    const boton = evento.target.closest("[data-cerrar]");
    if (boton) boton.closest("dialog").close();
    // Clic en el fondo oscuro (el propio <dialog>)
    if (evento.target instanceof HTMLDialogElement) evento.target.close();
});