/*
 * funciones.js — Funciones que usan todos los módulos
 * (alertas, modales, confirmación, pestañas y filtro de tablas).
 * Basado en funciones.js de la versión PHP. Aquí los datos ya vienen en la página
 * (los genera el servlet con JSP) y los formularios se envían con GET o POST.
 */

/* ---------- Alertas ---------- */

function alerta(mensaje, tipo = 'ok') {
    const div = document.createElement('div');
    div.className = 'alerta ' + tipo;
    div.textContent = mensaje;
    document.getElementById('alertas').appendChild(div);
    ocultarAlerta(div);
}

function ocultarAlerta(div) {
    setTimeout(() => div.classList.add('saliendo'), 3200);
    setTimeout(() => div.remove(), 3600);
}

/* ---------- Modales ---------- */

function abrirModal(id) {
    document.getElementById(id).classList.add('abierto');
}

function cerrarModal(id) {
    document.getElementById(id).classList.remove('abierto');
}

// Cerrar con clic afuera o con Escape
document.addEventListener('click', function (e) {
    if (e.target.classList.contains('modal')) e.target.classList.remove('abierto');
});
document.addEventListener('keydown', function (e) {
    if (e.key === 'Escape') document.querySelectorAll('.modal.abierto').forEach(m => m.classList.remove('abierto'));
});

// Ventana de confirmación. Uso: if (await confirmar('¿Seguro?')) { ... }
function confirmar(texto, textoBoton = 'Confirmar') {
    return new Promise(function (resolver) {
        const modal = document.createElement('div');
        modal.className = 'modal abierto';
        modal.innerHTML = `
            <div class="modal-caja modal-pequeno">
                <p class="modal-titulo">Confirmar acción</p>
                <p class="confirmar-texto">${escapar(texto)}</p>
                <div class="modal-botones">
                    <button type="button" class="btn-secundario" data-r="0">Cancelar</button>
                    <button type="button" class="btn-ingresar" data-r="1">${escapar(textoBoton)}</button>
                </div>
            </div>`;
        modal.addEventListener('click', function (e) {
            const r = e.target.dataset.r;
            if (r !== undefined || e.target === modal) {
                modal.remove();
                resolver(r === '1');
            }
        });
        document.body.appendChild(modal);
    });
}

// Los formularios con data-confirmar (eliminar, devolver) piden confirmación antes de enviarse por POST
document.querySelectorAll('form[data-confirmar]').forEach(function (form) {
    form.addEventListener('submit', async function (e) {
        if (form.dataset.confirmado) return;
        e.preventDefault();
        if (await confirmar(form.dataset.confirmar, form.dataset.boton || 'Confirmar')) {
            form.dataset.confirmado = '1';
            form.submit();
        }
    });
});

/* ---------- Formularios de registro ---------- */

// Abre el modal de un formulario vacío para registrar (el mismo modal sirve para editar)
function nuevoRegistro(idModal, titulo) {
    const modal = document.getElementById(idModal);
    const form = modal.querySelector('form');
    form.querySelectorAll('input:not([type=hidden])').forEach(i => i.value = i.dataset.defecto || '');
    form.querySelectorAll('select').forEach(s => s.selectedIndex = 0);
    form.querySelectorAll('input[data-id]').forEach(i => i.value = '');
    form.elements.accion.value = 'registrar';
    modal.querySelector('.modal-titulo').textContent = titulo;
    abrirModal(idModal);
}

/* ---------- Pestañas ---------- */

// Activa la pestaña pulsada y muestra su panel
function setTabs(boton, idPanel) {
    const vista = boton.closest('.vista-gestion');
    vista.querySelectorAll('.btn-tab').forEach(b => b.classList.remove('activo'));
    vista.querySelectorAll('.panel').forEach(p => p.classList.remove('activo'));
    boton.classList.add('activo');
    document.getElementById(idPanel).classList.add('activo');
}

/* ---------- Tablas ---------- */

// Oculta las filas que no contienen el texto buscado
function filtrarTabla(idTabla, texto) {
    const buscar = texto.toLowerCase().trim();
    document.querySelectorAll('#' + idTabla + ' tbody tr').forEach(function (fila) {
        if (fila.classList.contains('fila-vacia')) return;
        fila.style.display = fila.textContent.toLowerCase().includes(buscar) ? '' : 'none';
    });
}

/* ---------- Formatos ---------- */

// Evita que un texto se interprete como HTML
function escapar(texto) {
    const div = document.createElement('div');
    div.textContent = texto ?? '';
    return div.innerHTML;
}

/* ---------- Inicio ---------- */

// Las alertas que manda el servidor (resultado del último formulario) se ocultan solas
document.querySelectorAll('#alertas .alerta').forEach(ocultarAlerta);
