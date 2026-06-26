const API_BASE = '/ZooBD';

let especiesData = [];
let animalesData = [];
let habitatsData = [];
let dietasData = [];
let alertasData = [];

// ==================== FUNCIONES AUXILIARES ====================
function formatearFecha(fecha) {
    if (!fecha) return '';
    try {
        const d = new Date(fecha);
        if (isNaN(d.getTime())) return '';
        return d.toISOString().split('T')[0];
    } catch (e) {
        return '';
    }
}

function formatearFechaMostrar(fecha) {
    if (!fecha) return 'N/A';
    try {
        const d = new Date(fecha);
        if (isNaN(d.getTime())) return fecha;
        return d.toLocaleDateString('es-ES');
    } catch (e) {
        return fecha;
    }
}

// ==================== INICIALIZACIÓN ====================
document.addEventListener('DOMContentLoaded', () => {
    cargarEspecies();
    cargarAnimales();
    cargarHabitats();
    cargarDietas();
    cargarAlertas();
    cargarDashboard();
    
    document.querySelector('.close').onclick = () => cerrarModal();
    window.onclick = (event) => {
        if (event.target === document.getElementById('modal')) cerrarModal();
    };
});

function mostrarSeccion(seccion) {
    document.querySelectorAll('.seccion').forEach(s => s.classList.remove('active'));
    document.querySelectorAll('.nav-btn').forEach(b => b.classList.remove('active'));
    
    document.getElementById(`seccion${seccion.charAt(0).toUpperCase() + seccion.slice(1)}`).classList.add('active');
    event.target.classList.add('active');
    
    if (seccion === 'dashboard') cargarDashboard();
    if (seccion === 'alertas') cargarAnimalesObservacion();
}

function cerrarModal() {
    document.getElementById('modal').style.display = 'none';
}

// ==================== ESPECIES ====================
async function cargarEspecies() {
    try {
        const response = await fetch(`${API_BASE}/api/especies`);
        const data = await response.json();
        
        if (data.success && data.data) {
            especiesData = data.data;
            renderizarEspecies(especiesData);
            llenarFiltrosEspecies();
            document.getElementById('totalEspeciesDash').textContent = especiesData.length;
        }
    } catch (error) {
        console.error('Error:', error);
        Swal.fire({ icon: 'error', title: 'Error', text: 'No se pudieron cargar las especies', confirmButtonColor: '#ffd700' });
    }
}

function renderizarEspecies(especies) {
    const grid = document.getElementById('speciesGrid');
    if (!especies || especies.length === 0) {
        grid.innerHTML = '<div class="loading">No hay especies registradas</div>';
        return;
    }
    
    grid.innerHTML = especies.map(especie => `
        <div class="species-card">
            <div class="info">
                <h3>${especie.nombreComun || 'Sin nombre'}</h3>
                <div class="cientifico">${especie.nombreCientifico || ''}</div>
                <span class="clase">📚 ${especie.nombreClase || 'N/A'}</span>
                <span class="ecosistema">🏞️ ${especie.tipoEcosistema || 'N/A'}</span>
                <div class="badge">🍽️ ${especie.nombreDieta || 'N/A'}</div>
                <div class="acciones" style="margin-top: 10px;">
                    <button class="btn-edit" onclick="editarEspecie(${especie.idEspecie})">✏️ Editar</button>
                    <button class="btn-delete" onclick="eliminarEspecie(${especie.idEspecie})">🗑️ Eliminar</button>
                </div>
            </div>
        </div>
    `).join('');
}

function filtrarEspecies() {
    const searchTerm = document.getElementById('searchEspecie').value.toLowerCase();
    const claseFiltro = document.getElementById('filtroClase').value;
    
    let filtered = [...especiesData];
    if (searchTerm) {
        filtered = filtered.filter(e => (e.nombreComun && e.nombreComun.toLowerCase().includes(searchTerm)) || (e.nombreCientifico && e.nombreCientifico.toLowerCase().includes(searchTerm)));
    }
    if (claseFiltro) {
        filtered = filtered.filter(e => e.nombreClase === claseFiltro);
    }
    renderizarEspecies(filtered);
}

function llenarFiltrosEspecies() {
    const clases = [...new Set(especiesData.map(e => e.nombreClase).filter(c => c))];
    const select = document.getElementById('filtroClase');
    clases.forEach(clase => {
        const option = document.createElement('option');
        option.value = clase;
        option.textContent = clase;
        select.appendChild(option);
    });
}

function abrirModalEspecie() {
    const modal = document.getElementById('modal');
    const modalBody = document.getElementById('modalBody');
    
    modalBody.innerHTML = `
        <h2>➕ Nueva Especie</h2>
        <form id="formEspecie">
            <div class="form-group"><label>Nombre común:</label><input type="text" id="nombreComun" required></div>
            <div class="form-group"><label>Nombre científico:</label><input type="text" id="nombreCientifico" required></div>
            <div class="form-group"><label>Familia:</label><input type="text" id="nombreFamilia"></div>
            <div class="form-group"><label>Clase:</label><input type="text" id="nombreClase"></div>
            <div class="form-group"><label>Procedencia:</label><input type="text" id="procedencia"></div>
            <div class="form-actions">
                <button type="button" class="btn-primary" onclick="guardarEspecie()">Guardar</button>
                <button type="button" class="btn-danger" onclick="cerrarModal()">Cancelar</button>
            </div>
        </form>
    `;
    modal.style.display = 'block';
}

async function guardarEspecie() {
    const datos = {
        nombreComun: document.getElementById('nombreComun').value,
        nombreCientifico: document.getElementById('nombreCientifico').value,
        nombreFamilia: document.getElementById('nombreFamilia').value,
        nombreClase: document.getElementById('nombreClase').value,
        procedencia: document.getElementById('procedencia').value
    };
    
    const validacion = window.validarEspecie ? window.validarEspecie(datos) : { valido: true };
    if (validacion.valido === false) {
        window.mostrarErroresValidacion ? window.mostrarErroresValidacion(validacion.errores, 'Error en especie') : Swal.fire({ icon: 'error', title: 'Error', text: 'Datos inválidos' });
        return;
    }
    
    try {
        const response = await fetch(`${API_BASE}/api/especies`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(datos)
        });
        const data = await response.json();
        if (data.success) {
            Swal.fire({ icon: 'success', title: 'Éxito', text: 'Especie creada exitosamente', confirmButtonColor: '#ffd700', timer: 2000 });
            cerrarModal();
            cargarEspecies();
        } else {
            Swal.fire({ icon: 'error', title: 'Error', text: data.error, confirmButtonColor: '#ffd700' });
        }
    } catch (error) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'Error al guardar la especie', confirmButtonColor: '#ffd700' });
    }
}

async function editarEspecie(id) {
    const especie = especiesData.find(e => e.idEspecie === id);
    if (!especie) return;
    
    const modal = document.getElementById('modal');
    const modalBody = document.getElementById('modalBody');
    
    modalBody.innerHTML = `
        <h2>✏️ Editar Especie</h2>
        <form>
            <div class="form-group"><label>Nombre común:</label><input type="text" id="nombreComun" value="${especie.nombreComun || ''}" required></div>
            <div class="form-group"><label>Nombre científico:</label><input type="text" id="nombreCientifico" value="${especie.nombreCientifico || ''}" required></div>
            <div class="form-group"><label>Procedencia:</label><input type="text" id="procedencia" value="${especie.procedencia || ''}"></div>
            <div class="form-actions">
                <button type="button" class="btn-primary" onclick="actualizarEspecie(${id})">Actualizar</button>
                <button type="button" class="btn-danger" onclick="cerrarModal()">Cancelar</button>
            </div>
        </form>
    `;
    modal.style.display = 'block';
}

async function actualizarEspecie(id) {
    const datos = {
        idEspecie: id,
        nombreComun: document.getElementById('nombreComun').value,
        nombreCientifico: document.getElementById('nombreCientifico').value,
        procedencia: document.getElementById('procedencia').value
    };
    
    const validacion = window.validarEspecie ? window.validarEspecie(datos) : { valido: true };
    if (validacion.valido === false) {
        window.mostrarErroresValidacion ? window.mostrarErroresValidacion(validacion.errores, 'Error en especie') : Swal.fire({ icon: 'error', title: 'Error', text: 'Datos inválidos' });
        return;
    }
    
    try {
        const response = await fetch(`${API_BASE}/api/especies`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(datos)
        });
        const data = await response.json();
        if (data.success) {
            Swal.fire({ icon: 'success', title: 'Éxito', text: 'Especie actualizada exitosamente', confirmButtonColor: '#ffd700', timer: 2000 });
            cerrarModal();
            cargarEspecies();
        } else {
            Swal.fire({ icon: 'error', title: 'Error', text: data.error, confirmButtonColor: '#ffd700' });
        }
    } catch (error) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'Error al actualizar', confirmButtonColor: '#ffd700' });
    }
}

function eliminarEspecie(id) {
    Swal.fire({
        title: '¿Eliminar especie?',
        text: 'Esta acción no se puede deshacer',
        icon: 'warning',
        showCancelButton: true,
        confirmButtonColor: '#d33',
        cancelButtonColor: '#3085d6',
        confirmButtonText: 'Sí, eliminar',
        cancelButtonText: 'Cancelar'
    }).then(async (result) => {
        if (result.isConfirmed) {
            try {
                const response = await fetch(`${API_BASE}/api/especies?id=${id}`, { method: 'DELETE' });
                const data = await response.json();
                if (data.success) {
                    Swal.fire({ icon: 'success', title: 'Eliminada', text: 'Especie eliminada exitosamente', confirmButtonColor: '#ffd700', timer: 2000 });
                    cargarEspecies();
                } else {
                    Swal.fire({ icon: 'error', title: 'Error', text: data.error, confirmButtonColor: '#ffd700' });
                }
            } catch (error) {
                Swal.fire({ icon: 'error', title: 'Error', text: 'Error al eliminar', confirmButtonColor: '#ffd700' });
            }
        }
    });
}

// ==================== ANIMALES ====================
// ==================== FUNCIONES DE ANIMAL ====================

async function cargarAnimales() {
    try {
        const response = await fetch(`${API_BASE}/api/animales`);
        const data = await response.json();
        
        if (data.success && data.data) {
            animalesData = data.data;
            renderizarAnimales(animalesData);
            llenarFiltrosAnimales();
            document.getElementById('totalAnimalesDash').textContent = animalesData.length;
        }
    } catch (error) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'No se pudieron cargar los animales', confirmButtonColor: '#ffd700' });
    }
}

function renderizarAnimales(animales) {
    const grid = document.getElementById('animalsGrid');
    if (!animales || animales.length === 0) {
        grid.innerHTML = '<div class="loading">No hay animales registrados</div>';
        return;
    }
    
    grid.innerHTML = animales.map(animal => {
        const especie = especiesData.find(e => e.idEspecie === animal.idEspecie);
        return `
            <div class="animal-card">
                <img src="${animal.urlImagen || ''}" onerror="this.src='https://placehold.co/100x100/2d2a1e/ffd700?text=🐾'">
                <div class="info">
                    <h3>${escapeHtml(animal.nombre || 'Sin nombre')}</h3>
                    <p><strong>Especie:</strong> ${especie ? escapeHtml(especie.nombreComun) : 'N/A'}</p>
                    <p><strong>Sexo:</strong> ${animal.sexo === 'M' ? 'Macho' : 'Hembra'}</p>
                    <p><strong>Nacimiento:</strong> ${formatearFechaMostrar(animal.fechaNacimiento)}</p>
                    <p><strong>Estado:</strong> ${animal.estadoSalud}</p>
                    <div class="acciones">
                        <button class="btn-edit" onclick="editarAnimal(${animal.idAnimal})">✏️ Editar</button>
                        <button class="btn-delete" onclick="eliminarAnimal(${animal.idAnimal})">🗑️ Eliminar</button>
                        <button class="btn-primary" onclick="registrarAlerta(${animal.idAnimal}, '${escapeHtml(animal.nombre)}')">⚠️ Alerta</button>
                    </div>
                </div>
            </div>
        `;
    }).join('');
}

function llenarFiltrosAnimales() {
    const especies = [...new Set(animalesData.map(a => {
        const e = especiesData.find(e => e.idEspecie === a.idEspecie);
        return e ? e.nombreComun : null;
    }).filter(e => e))];
    
    const select = document.getElementById('filtroEspecieAnimal');
    especies.forEach(especie => {
        const option = document.createElement('option');
        option.value = especie;
        option.textContent = especie;
        select.appendChild(option);
    });
}

function filtrarAnimales() {
    const searchTerm = document.getElementById('searchAnimal').value.toLowerCase();
    const especieFiltro = document.getElementById('filtroEspecieAnimal').value;
    const saludFiltro = document.getElementById('filtroSalud').value;
    
    let filtered = [...animalesData];
    if (searchTerm) {
        filtered = filtered.filter(a => a.nombre && a.nombre.toLowerCase().includes(searchTerm));
    }
    if (especieFiltro) {
        filtered = filtered.filter(a => {
            const e = especiesData.find(e => e.idEspecie === a.idEspecie);
            return e && e.nombreComun === especieFiltro;
        });
    }
    if (saludFiltro) {
        filtered = filtered.filter(a => a.estadoSalud === saludFiltro);
    }
    renderizarAnimales(filtered);
}

function abrirModalAnimal() {
    const modal = document.getElementById('modal');
    const modalBody = document.getElementById('modalBody');
    
    modalBody.innerHTML = `
        <h2>➕ Nuevo Animal</h2>
        <form>
            <div class="form-group">
                <label>Nombre:</label>
                <input type="text" id="nombreAnimal" required>
                <small style="color: #ffd700; font-size: 11px;">Solo letras, espacios, Ñ y acentos. Sin números ni símbolos.</small>
            </div>
            <div class="form-group">
                <label>Especie:</label>
                <select id="especieAnimal">
                    ${especiesData.map(e => `<option value="${e.idEspecie}">${escapeHtml(e.nombreComun)}</option>`).join('')}
                </select>
            </div>
            <div class="form-group">
                <label>Sexo:</label>
                <select id="sexoAnimal">
                    <option value="M">Macho</option>
                    <option value="F">Hembra</option>
                </select>
            </div>
            <div class="form-group">
                <label>Fecha nacimiento:</label>
                <input type="date" id="fechaNacimiento">
                <small style="color: #ffd700; font-size: 11px;">La fecha no puede ser futura</small>
            </div>
            <div class="form-group">
                <label>Estado de salud:</label>
                <select id="estadoSalud">
                    <option value="Excelente">Excelente</option>
                    <option value="Bueno">Bueno</option>
                    <option value="Regular">Regular</option>
                    <option value="En observación">En observación</option>
                    <option value="Crítico">Crítico</option>
                </select>
            </div>
            <div class="form-group">
                <label>URL Imagen:</label>
                <input type="text" id="urlImagen">
            </div>
            <div class="form-actions">
                <button type="button" class="btn-primary" onclick="guardarAnimal()">Guardar</button>
                <button type="button" class="btn-danger" onclick="cerrarModal()">Cancelar</button>
            </div>
        </form>
    `;
    modal.style.display = 'block';
}

async function guardarAnimal() {
    const nombre = document.getElementById('nombreAnimal').value.trim();
    
    const soloLetrasRegex = /^[a-zA-ZáéíóúÁÉÍÓÚñÑ\s]{2,50}$/;
    const simbolosProhibidos = /[0-9!@#$%^&*()_+\=\[\]{};':"\\|,.<>\/?]/;
    
    if (!nombre) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'El nombre del animal es requerido', confirmButtonColor: '#ffd700' });
        return;
    }
    
    if (!soloLetrasRegex.test(nombre)) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'El nombre solo puede contener letras, espacios, Ñ y acentos. No se permiten números ni símbolos.', confirmButtonColor: '#ffd700' });
        return;
    }
    
    if (simbolosProhibidos.test(nombre)) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'No se permiten números ni símbolos especiales en el nombre.', confirmButtonColor: '#ffd700' });
        return;
    }
    
    const fechaNacimiento = document.getElementById('fechaNacimiento').value;
    const fechaRegex = /^\d{4}-\d{2}-\d{2}$/;
    
    if (fechaNacimiento && fechaNacimiento !== '') {
        if (!fechaRegex.test(fechaNacimiento)) {
            Swal.fire({ icon: 'error', title: 'Error', text: 'Formato de fecha inválido. Use YYYY-MM-DD', confirmButtonColor: '#ffd700' });
            return;
        }
        
        const fecha = new Date(fechaNacimiento);
        const hoy = new Date();
        hoy.setHours(0, 0, 0, 0);
        
        if (fecha > hoy) {
            Swal.fire({ icon: 'error', title: 'Error', text: 'La fecha de nacimiento no puede ser futura', confirmButtonColor: '#ffd700' });
            return;
        }
        
        const fechaMinima = new Date(1900, 0, 1);
        if (fecha < fechaMinima) {
            Swal.fire({ icon: 'error', title: 'Error', text: 'La fecha es demasiado antigua (anterior a 1900)', confirmButtonColor: '#ffd700' });
            return;
        }
    }
    
    const datos = {
        nombre: nombre,
        idEspecie: parseInt(document.getElementById('especieAnimal').value),
        sexo: document.getElementById('sexoAnimal').value,
        fechaNacimiento: fechaNacimiento || null,
        estadoSalud: document.getElementById('estadoSalud').value,
        urlImagen: document.getElementById('urlImagen').value
    };
    
    try {
        const response = await fetch(`${API_BASE}/api/registrarAnimal`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(datos)
        });
        const data = await response.json();
        if (data.success) {
            Swal.fire({ icon: 'success', title: 'Éxito', text: data.message || 'Animal registrado exitosamente', confirmButtonColor: '#ffd700', timer: 2000 });
            cerrarModal();
            cargarAnimales();
        } else {
            Swal.fire({ icon: 'error', title: 'Error', text: data.error, confirmButtonColor: '#ffd700' });
        }
    } catch (error) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'Error al guardar el animal', confirmButtonColor: '#ffd700' });
    }
}

async function editarAnimal(id) {
    const animal = animalesData.find(a => a.idAnimal === id);
    if (!animal) return;
    
    const modal = document.getElementById('modal');
    const modalBody = document.getElementById('modalBody');
    
    let fechaFormateada = '';
    if (animal.fechaNacimiento) {
        try {
            const fecha = new Date(animal.fechaNacimiento);
            if (!isNaN(fecha.getTime())) {
                fechaFormateada = fecha.toISOString().split('T')[0];
            }
        } catch(e) {}
    }
    
    modalBody.innerHTML = `
        <h2>✏️ Editar Animal</h2>
        <form>
            <div class="form-group">
                <label>Nombre:</label>
                <input type="text" id="nombreAnimal" value="${escapeHtml(animal.nombre || '')}" required>
                <small style="color: #ffd700; font-size: 11px;">Solo letras, espacios, Ñ y acentos. Sin números ni símbolos.</small>
            </div>
            <div class="form-group">
                <label>Especie:</label>
                <select id="especieAnimal">
                    ${especiesData.map(e => `<option value="${e.idEspecie}" ${e.idEspecie === animal.idEspecie ? 'selected' : ''}>${escapeHtml(e.nombreComun)}</option>`).join('')}
                </select>
            </div>
            <div class="form-group">
                <label>Sexo:</label>
                <select id="sexoAnimal">
                    <option value="M" ${animal.sexo === 'M' ? 'selected' : ''}>Macho</option>
                    <option value="F" ${animal.sexo === 'F' ? 'selected' : ''}>Hembra</option>
                </select>
            </div>
            <div class="form-group">
                <label>Fecha nacimiento:</label>
                <input type="date" id="fechaNacimiento" value="${fechaFormateada}">
                <small style="color: #ffd700; font-size: 11px;">La fecha no puede ser futura</small>
            </div>
            <div class="form-group">
                <label>Estado de salud:</label>
                <select id="estadoSalud">
                    <option value="Excelente" ${animal.estadoSalud === 'Excelente' ? 'selected' : ''}>Excelente</option>
                    <option value="Bueno" ${animal.estadoSalud === 'Bueno' ? 'selected' : ''}>Bueno</option>
                    <option value="Regular" ${animal.estadoSalud === 'Regular' ? 'selected' : ''}>Regular</option>
                    <option value="En observación" ${animal.estadoSalud === 'En observación' ? 'selected' : ''}>En observación</option>
                    <option value="Crítico" ${animal.estadoSalud === 'Crítico' ? 'selected' : ''}>Crítico</option>
                </select>
            </div>
            <div class="form-group">
                <label>URL Imagen:</label>
                <input type="text" id="urlImagen" value="${animal.urlImagen || ''}">
            </div>
            <div class="form-actions">
                <button type="button" class="btn-primary" onclick="actualizarAnimal(${id})">Actualizar</button>
                <button type="button" class="btn-danger" onclick="cerrarModal()">Cancelar</button>
            </div>
        </form>
    `;
    modal.style.display = 'block';
}

async function actualizarAnimal(id) {
    const nombre = document.getElementById('nombreAnimal').value.trim();
    const soloLetrasRegex = /^[a-zA-ZáéíóúÁÉÍÓÚñÑ\s]{2,50}$/;
    const simbolosProhibidos = /[0-9!@#$%^&*()_+\=\[\]{};':"\\|,.<>\/?]/;
    
    if (!nombre) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'El nombre del animal es requerido', confirmButtonColor: '#ffd700' });
        return;
    }
    
    if (!soloLetrasRegex.test(nombre)) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'El nombre solo puede contener letras, espacios, Ñ y acentos. No se permiten números ni símbolos.', confirmButtonColor: '#ffd700' });
        return;
    }
    
    if (simbolosProhibidos.test(nombre)) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'No se permiten números ni símbolos especiales en el nombre.', confirmButtonColor: '#ffd700' });
        return;
    }
    
    const fechaNacimiento = document.getElementById('fechaNacimiento').value;
    const fechaRegex = /^\d{4}-\d{2}-\d{2}$/;
    
    if (fechaNacimiento && fechaNacimiento !== '') {
        if (!fechaRegex.test(fechaNacimiento)) {
            Swal.fire({ icon: 'error', title: 'Error', text: 'Formato de fecha inválido. Use YYYY-MM-DD', confirmButtonColor: '#ffd700' });
            return;
        }
        
        const fecha = new Date(fechaNacimiento);
        const hoy = new Date();
        hoy.setHours(0, 0, 0, 0);
        
        if (fecha > hoy) {
            Swal.fire({ icon: 'error', title: 'Error', text: 'La fecha de nacimiento no puede ser futura', confirmButtonColor: '#ffd700' });
            return;
        }
        
        const fechaMinima = new Date(1900, 0, 1);
        if (fecha < fechaMinima) {
            Swal.fire({ icon: 'error', title: 'Error', text: 'La fecha es demasiado antigua (anterior a 1900)', confirmButtonColor: '#ffd700' });
            return;
        }
    }
    
    const datos = {
        idAnimal: id,
        nombre: nombre,
        idEspecie: parseInt(document.getElementById('especieAnimal').value),
        sexo: document.getElementById('sexoAnimal').value,
        fechaNacimiento: fechaNacimiento || null,
        estadoSalud: document.getElementById('estadoSalud').value,
        urlImagen: document.getElementById('urlImagen').value
    };
    
    try {
        const response = await fetch(`${API_BASE}/api/animales`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(datos)
        });
        const data = await response.json();
        if (data.success) {
            Swal.fire({ icon: 'success', title: 'Éxito', text: 'Animal actualizado exitosamente', confirmButtonColor: '#ffd700', timer: 2000 });
            cerrarModal();
            cargarAnimales();
        } else {
            Swal.fire({ icon: 'error', title: 'Error', text: data.error, confirmButtonColor: '#ffd700' });
        }
    } catch (error) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'Error al actualizar el animal', confirmButtonColor: '#ffd700' });
    }
}

function eliminarAnimal(id) {
    Swal.fire({
        title: '¿Eliminar animal?',
        text: 'Esta acción no se puede deshacer',
        icon: 'warning',
        showCancelButton: true,
        confirmButtonColor: '#d33',
        cancelButtonColor: '#3085d6',
        confirmButtonText: 'Sí, eliminar',
        cancelButtonText: 'Cancelar'
    }).then(async (result) => {
        if (result.isConfirmed) {
            try {
                const response = await fetch(`${API_BASE}/api/animales?id=${id}`, { method: 'DELETE' });
                const data = await response.json();
                if (data.success) {
                    Swal.fire({ icon: 'success', title: 'Eliminado', text: 'Animal eliminado exitosamente', confirmButtonColor: '#ffd700', timer: 2000 });
                    cargarAnimales();
                } else {
                    Swal.fire({ icon: 'error', title: 'Error', text: data.error, confirmButtonColor: '#ffd700' });
                }
            } catch (error) {
                Swal.fire({ icon: 'error', title: 'Error', text: 'Error al eliminar', confirmButtonColor: '#ffd700' });
            }
        }
    });
}

function registrarAlerta(idAnimal, nombreAnimal) {
    Swal.fire({
        title: `Registrar alerta para ${nombreAnimal}`,
        input: 'textarea',
        inputLabel: 'Detalle de la alerta médica:',
        inputPlaceholder: 'Escribe aquí el motivo de la alerta...',
        showCancelButton: true,
        confirmButtonText: 'Registrar',
        cancelButtonText: 'Cancelar',
        confirmButtonColor: '#ffd700'
    }).then(async (result) => {
        if (result.value) {
            try {
                const response = await fetch(`${API_BASE}/api/alertas`, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ idAnimal, detalle: result.value })
                });
                const data = await response.json();
                if (data.success) {
                    Swal.fire({ icon: 'success', title: 'Registrada', text: 'Alerta médica registrada exitosamente', confirmButtonColor: '#ffd700', timer: 2000 });
                    cargarAlertas();
                } else {
                    Swal.fire({ icon: 'error', title: 'Error', text: data.error, confirmButtonColor: '#ffd700' });
                }
            } catch (error) {
                Swal.fire({ icon: 'error', title: 'Error', text: 'Error al registrar la alerta', confirmButtonColor: '#ffd700' });
            }
        }
    });
}

// Función auxiliar
function escapeHtml(str) {
    if (!str) return '';
    return str
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
}

// ==================== FUNCIONES DE HÁBITAT ====================

async function cargarHabitats() {
    try {
        const response = await fetch(`${API_BASE}/api/habitats`);
        const data = await response.json();
        if (data.success && data.data) {
            habitatsData = data.data;
            renderizarHabitats(habitatsData);
            document.getElementById('totalHabitatsDash').textContent = habitatsData.length;
        }
    } catch (error) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'No se pudieron cargar los hábitats', confirmButtonColor: '#ffd700' });
    }
}

function renderizarHabitats(habitats) {
    const grid = document.getElementById('habitatsGrid');
    if (!habitats || habitats.length === 0) {
        grid.innerHTML = '<div class="loading">No hay hábitats</div>';
        return;
    }
    
    grid.innerHTML = habitats.map(h => `
        <div class="habitat-card">
            <h3>🏞️ ${escapeHtml(h.nombreHabitat)}</h3>
            <p><strong>Ecosistema:</strong> ${escapeHtml(h.tipoEcosistema)}</p>
            <p><strong>País:</strong> ${escapeHtml(h.paisOrigen)}</p>
            <p><strong>Clima:</strong> ${escapeHtml(h.clima)}</p>
            <p><strong>Capacidad:</strong> ${h.capacidadMaxima}</p>
            <div class="acciones" style="margin-top: 10px;">
                <button class="btn-edit" onclick="editarHabitat(${h.idHabitat})">✏️ Editar</button>
                <button class="btn-delete" onclick="eliminarHabitat(${h.idHabitat})">🗑️ Eliminar</button>
            </div>
        </div>
    `).join('');
}

function abrirModalHabitat() {
    const modal = document.getElementById('modal');
    const modalBody = document.getElementById('modalBody');
    modalBody.innerHTML = `
        <h2>➕ Nuevo Hábitat</h2>
        <form>
            <div class="form-group">
                <label>Nombre del hábitat:</label>
                <input type="text" id="nombreHabitat" required>
                <small style="color: #ffd700; font-size: 11px;">Solo letras, espacios y acentos. Sin números ni símbolos.</small>
            </div>
            <div class="form-group">
                <label>Tipo de ecosistema:</label>
                <input type="text" id="tipoEcosistema" required>
                <small style="color: #ffd700; font-size: 11px;">Solo letras, espacios y acentos.</small>
            </div>
            <div class="form-group">
                <label>País de origen:</label>
                <input type="text" id="paisOrigen" required>
                <small style="color: #ffd700; font-size: 11px;">Solo letras, espacios y acentos.</small>
            </div>
            <div class="form-group">
                <label>Clima:</label>
                <input type="text" id="clima" required>
                <small style="color: #ffd700; font-size: 11px;">Solo letras, espacios, acentos y comas.</small>
            </div>
            <div class="form-group">
                <label>Capacidad máxima:</label>
                <input type="number" id="capacidadMaxima" required min="1" max="500">
                <small style="color: #ffd700; font-size: 11px;">Número entre 1 y 500.</small>
            </div>
            <div class="form-actions">
                <button type="button" class="btn-primary" onclick="guardarHabitat()">Guardar</button>
                <button type="button" class="btn-danger" onclick="cerrarModal()">Cancelar</button>
            </div>
        </form>
    `;
    modal.style.display = 'block';
}

async function guardarHabitat() {
    const nombreHabitat = document.getElementById('nombreHabitat').value.trim();
    const tipoEcosistema = document.getElementById('tipoEcosistema').value.trim();
    const paisOrigen = document.getElementById('paisOrigen').value.trim();
    const clima = document.getElementById('clima').value.trim();
    const capacidad = parseInt(document.getElementById('capacidadMaxima').value);
    
    const soloLetrasRegex = /^[a-zA-ZáéíóúÁÉÍÓÚñÑ\s]{2,50}$/;
    const climaRegex = /^[a-zA-ZáéíóúÁÉÍÓÚñÑ\s,]{2,40}$/;
    
    // Validar nombre del hábitat
    if (!nombreHabitat) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'El nombre del hábitat es requerido', confirmButtonColor: '#ffd700' });
        return;
    }
    if (!soloLetrasRegex.test(nombreHabitat)) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'El nombre solo puede contener letras, espacios, Ñ y acentos. Sin números ni símbolos.', confirmButtonColor: '#ffd700' });
        return;
    }
    
    // Validar tipo de ecosistema
    if (!tipoEcosistema) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'El tipo de ecosistema es requerido', confirmButtonColor: '#ffd700' });
        return;
    }
    if (!soloLetrasRegex.test(tipoEcosistema)) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'El ecosistema solo puede contener letras, espacios, Ñ y acentos.', confirmButtonColor: '#ffd700' });
        return;
    }
    
    // Validar país de origen
    if (!paisOrigen) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'El país de origen es requerido', confirmButtonColor: '#ffd700' });
        return;
    }
    if (!soloLetrasRegex.test(paisOrigen)) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'El país solo puede contener letras, espacios, Ñ y acentos.', confirmButtonColor: '#ffd700' });
        return;
    }
    
    // Validar clima
    if (!clima) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'El clima es requerido', confirmButtonColor: '#ffd700' });
        return;
    }
    if (!climaRegex.test(clima)) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'El clima solo puede contener letras, espacios, acentos y comas.', confirmButtonColor: '#ffd700' });
        return;
    }
    
    // Validar capacidad
    if (isNaN(capacidad) || capacidad < 1) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'La capacidad debe ser un número mayor a 0', confirmButtonColor: '#ffd700' });
        return;
    }
    if (capacidad > 500) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'La capacidad no puede exceder 500', confirmButtonColor: '#ffd700' });
        return;
    }
    
    const datos = {
        nombreHabitat: nombreHabitat,
        tipoEcosistema: tipoEcosistema,
        paisOrigen: paisOrigen,
        clima: clima,
        capacidadMaxima: capacidad
    };
    
    try {
        const response = await fetch(`${API_BASE}/api/habitats`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(datos)
        });
        const data = await response.json();
        if (data.success) {
            Swal.fire({ icon: 'success', title: 'Éxito', text: 'Hábitat creado exitosamente', confirmButtonColor: '#ffd700', timer: 2000 });
            cerrarModal();
            cargarHabitats();
        } else {
            Swal.fire({ icon: 'error', title: 'Error', text: data.error, confirmButtonColor: '#ffd700' });
        }
    } catch (error) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'Error al guardar el hábitat', confirmButtonColor: '#ffd700' });
    }
}

async function editarHabitat(id) {
    try {
        const response = await fetch(`${API_BASE}/api/habitats?id=${id}`);
        const data = await response.json();
        
        if (data.success && data.data) {
            const habitat = data.data;
            const modal = document.getElementById('modal');
            const modalBody = document.getElementById('modalBody');
            
            modalBody.innerHTML = `
                <h2>✏️ Editar Hábitat</h2>
                <form>
                    <div class="form-group">
                        <label>Nombre del hábitat:</label>
                        <input type="text" id="nombreHabitat" value="${escapeHtml(habitat.nombreHabitat)}" required>
                        <small style="color: #ffd700; font-size: 11px;">Solo letras, espacios y acentos. Sin números ni símbolos.</small>
                    </div>
                    <div class="form-group">
                        <label>Tipo de ecosistema:</label>
                        <input type="text" id="tipoEcosistema" value="${escapeHtml(habitat.tipoEcosistema)}" required>
                        <small style="color: #ffd700; font-size: 11px;">Solo letras, espacios y acentos.</small>
                    </div>
                    <div class="form-group">
                        <label>País de origen:</label>
                        <input type="text" id="paisOrigen" value="${escapeHtml(habitat.paisOrigen)}" required>
                        <small style="color: #ffd700; font-size: 11px;">Solo letras, espacios y acentos.</small>
                    </div>
                    <div class="form-group">
                        <label>Clima:</label>
                        <input type="text" id="clima" value="${escapeHtml(habitat.clima)}" required>
                        <small style="color: #ffd700; font-size: 11px;">Solo letras, espacios, acentos y comas.</small>
                    </div>
                    <div class="form-group">
                        <label>Capacidad máxima:</label>
                        <input type="number" id="capacidadMaxima" value="${habitat.capacidadMaxima}" required min="1" max="500">
                        <small style="color: #ffd700; font-size: 11px;">Número entre 1 y 500.</small>
                    </div>
                    <div class="form-actions">
                        <button type="button" class="btn-primary" onclick="actualizarHabitat(${id})">Actualizar</button>
                        <button type="button" class="btn-danger" onclick="cerrarModal()">Cancelar</button>
                    </div>
                </form>
            `;
            modal.style.display = 'block';
        }
    } catch (error) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'Error al cargar el hábitat', confirmButtonColor: '#ffd700' });
    }
}

async function actualizarHabitat(id) {
    const nombreHabitat = document.getElementById('nombreHabitat').value.trim();
    const tipoEcosistema = document.getElementById('tipoEcosistema').value.trim();
    const paisOrigen = document.getElementById('paisOrigen').value.trim();
    const clima = document.getElementById('clima').value.trim();
    const capacidad = parseInt(document.getElementById('capacidadMaxima').value);
    
    const soloLetrasRegex = /^[a-zA-ZáéíóúÁÉÍÓÚñÑ\s]{2,50}$/;
    const climaRegex = /^[a-zA-ZáéíóúÁÉÍÓÚñÑ\s,]{2,40}$/;
    
    // Validar nombre del hábitat
    if (!nombreHabitat) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'El nombre del hábitat es requerido', confirmButtonColor: '#ffd700' });
        return;
    }
    if (!soloLetrasRegex.test(nombreHabitat)) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'El nombre solo puede contener letras, espacios, Ñ y acentos. Sin números ni símbolos.', confirmButtonColor: '#ffd700' });
        return;
    }
    
    // Validar tipo de ecosistema
    if (!tipoEcosistema) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'El tipo de ecosistema es requerido', confirmButtonColor: '#ffd700' });
        return;
    }
    if (!soloLetrasRegex.test(tipoEcosistema)) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'El ecosistema solo puede contener letras, espacios, Ñ y acentos.', confirmButtonColor: '#ffd700' });
        return;
    }
    
    // Validar país de origen
    if (!paisOrigen) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'El país de origen es requerido', confirmButtonColor: '#ffd700' });
        return;
    }
    if (!soloLetrasRegex.test(paisOrigen)) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'El país solo puede contener letras, espacios, Ñ y acentos.', confirmButtonColor: '#ffd700' });
        return;
    }
    
    // Validar clima
    if (!clima) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'El clima es requerido', confirmButtonColor: '#ffd700' });
        return;
    }
    if (!climaRegex.test(clima)) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'El clima solo puede contener letras, espacios, acentos y comas.', confirmButtonColor: '#ffd700' });
        return;
    }
    
    // Validar capacidad
    if (isNaN(capacidad) || capacidad < 1) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'La capacidad debe ser un número mayor a 0', confirmButtonColor: '#ffd700' });
        return;
    }
    if (capacidad > 500) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'La capacidad no puede exceder 500', confirmButtonColor: '#ffd700' });
        return;
    }
    
    const datos = {
        idHabitat: id,
        nombreHabitat: nombreHabitat,
        tipoEcosistema: tipoEcosistema,
        paisOrigen: paisOrigen,
        clima: clima,
        capacidadMaxima: capacidad
    };
    
    try {
        const response = await fetch(`${API_BASE}/api/habitats`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(datos)
        });
        const data = await response.json();
        if (data.success) {
            Swal.fire({ icon: 'success', title: 'Éxito', text: 'Hábitat actualizado exitosamente', confirmButtonColor: '#ffd700', timer: 2000 });
            cerrarModal();
            cargarHabitats();
        } else {
            Swal.fire({ icon: 'error', title: 'Error', text: data.error, confirmButtonColor: '#ffd700' });
        }
    } catch (error) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'Error al actualizar el hábitat', confirmButtonColor: '#ffd700' });
    }
}

function eliminarHabitat(id) {
    Swal.fire({
        title: '¿Eliminar hábitat?',
        text: 'Esta acción no se puede deshacer',
        icon: 'warning',
        showCancelButton: true,
        confirmButtonColor: '#d33',
        cancelButtonColor: '#3085d6',
        confirmButtonText: 'Sí, eliminar',
        cancelButtonText: 'Cancelar'
    }).then(async (result) => {
        if (result.isConfirmed) {
            try {
                const response = await fetch(`${API_BASE}/api/habitats?id=${id}`, { method: 'DELETE' });
                const data = await response.json();
                if (data.success) {
                    Swal.fire({ icon: 'success', title: 'Eliminado', text: 'Hábitat eliminado exitosamente', confirmButtonColor: '#ffd700', timer: 2000 });
                    cargarHabitats();
                } else {
                    Swal.fire({ icon: 'error', title: 'Error', text: data.error, confirmButtonColor: '#ffd700' });
                }
            } catch (error) {
                Swal.fire({ icon: 'error', title: 'Error', text: 'Error al eliminar', confirmButtonColor: '#ffd700' });
            }
        }
    });
}

// ==================== DIETAS ====================
// ==================== FUNCIONES DE DIETA ====================

async function cargarDietas() {
    try {
        const response = await fetch(`${API_BASE}/api/dietas`);
        const data = await response.json();
        if (data.success && data.data) {
            dietasData = data.data;
            renderizarDietas(dietasData);
        }
    } catch (error) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'No se pudieron cargar las dietas', confirmButtonColor: '#ffd700' });
    }
}

function renderizarDietas(dietas) {
    const grid = document.getElementById('dietasGrid');
    if (!dietas || dietas.length === 0) {
        grid.innerHTML = '<div class="loading">No hay dietas</div>';
        return;
    }
    
    grid.innerHTML = dietas.map(d => `
        <div class="dieta-card">
            <h3>🍽️ ${escapeHtml(d.nombreDieta)}</h3>
            <p><strong>Alimento:</strong> ${escapeHtml(d.alimentoTipo)}</p>
            <p><strong>Volumen:</strong> ${escapeHtml(d.alimentoVolumen)}</p>
            <p><strong>Frecuencia:</strong> ${escapeHtml(d.frecuencia)}</p>
            ${d.requerimientosEspeciales ? `<p><strong>Especial:</strong> ${escapeHtml(d.requerimientosEspeciales)}</p>` : ''}
            <div class="acciones" style="margin-top: 10px;">
                <button class="btn-edit" onclick="editarDieta(${d.idDieta})">✏️ Editar</button>
                <button class="btn-delete" onclick="eliminarDieta(${d.idDieta})">🗑️ Eliminar</button>
            </div>
        </div>
    `).join('');
}

function abrirModalDieta() {
    const modal = document.getElementById('modal');
    const modalBody = document.getElementById('modalBody');
    modalBody.innerHTML = `
        <h2>➕ Nueva Dieta</h2>
        <form>
            <div class="form-group">
                <label>Nombre de la dieta:</label>
                <input type="text" id="nombreDieta" required placeholder="Ej: Carnívora, Herbívora, Omnívora">
                <small style="color: #ffd700; font-size: 11px;">Solo letras, espacios y acentos.</small>
            </div>
            <div class="form-group">
                <label>Tipo de alimento:</label>
                <input type="text" id="alimentoTipo" required placeholder="Ej: Pescado graso y carne roja">
                <small style="color: #ffd700; font-size: 11px;">Describe los alimentos que consume.</small>
            </div>
            <div class="form-group">
                <label>Volumen:</label>
                <input type="text" id="alimentoVolumen" required placeholder="Ej: 7 Kilogramos, 2.5 kg, 350 Gramos">
                <small style="color: #ffd700; font-size: 11px;">Ej: 7 Kilogramos, 2.5 kg, 350 Gramos</small>
            </div>
            <div class="form-group">
                <label>Frecuencia:</label>
                <input type="text" id="frecuencia" required placeholder="Ej: 2 veces al día, 1 vez al día, Cada 3 días">
                <small style="color: #ffd700; font-size: 11px;">Ej: 2 veces al día, Diaria, Cada 3 días</small>
            </div>
            <div class="form-group">
                <label>Requerimientos especiales (opcional):</label>
                <textarea id="requerimientosEspeciales" rows="3" placeholder="Ej: Servir congelado ocasionalmente, Suplemento de calcio..."></textarea>
                <small style="color: #ffd700; font-size: 11px;">Información adicional sobre la alimentación.</small>
            </div>
            <div class="form-actions">
                <button type="button" class="btn-primary" onclick="guardarDieta()">Guardar</button>
                <button type="button" class="btn-danger" onclick="cerrarModal()">Cancelar</button>
            </div>
        </form>
    `;
    modal.style.display = 'block';
}

async function guardarDieta() {
    const nombreDieta = document.getElementById('nombreDieta').value.trim();
    const alimentoTipo = document.getElementById('alimentoTipo').value.trim();
    const alimentoVolumen = document.getElementById('alimentoVolumen').value.trim();
    const frecuencia = document.getElementById('frecuencia').value.trim();
    const requerimientosEspeciales = document.getElementById('requerimientosEspeciales').value.trim();
    
    const soloLetrasRegex = /^[a-zA-ZáéíóúÁÉÍÓÚñÑ\s]{2,50}$/;
    
    // Validar nombre de la dieta
    if (!nombreDieta) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'El nombre de la dieta es requerido', confirmButtonColor: '#ffd700' });
        return;
    }
    if (!soloLetrasRegex.test(nombreDieta)) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'El nombre solo puede contener letras, espacios, Ñ y acentos. Sin números ni símbolos.', confirmButtonColor: '#ffd700' });
        return;
    }
    if (nombreDieta.length < 3) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'El nombre debe tener al menos 3 caracteres', confirmButtonColor: '#ffd700' });
        return;
    }
    if (nombreDieta.length > 50) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'El nombre no puede exceder 50 caracteres', confirmButtonColor: '#ffd700' });
        return;
    }
    
    // Validar tipo de alimento
    if (!alimentoTipo) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'El tipo de alimento es requerido', confirmButtonColor: '#ffd700' });
        return;
    }
    if (alimentoTipo.length < 3) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'El tipo de alimento debe tener al menos 3 caracteres', confirmButtonColor: '#ffd700' });
        return;
    }
    if (alimentoTipo.length > 100) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'El tipo de alimento no puede exceder 100 caracteres', confirmButtonColor: '#ffd700' });
        return;
    }
    
    // Validar volumen
    if (!alimentoVolumen) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'El volumen de alimento es requerido', confirmButtonColor: '#ffd700' });
        return;
    }
    if (alimentoVolumen.length > 50) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'El volumen no puede exceder 50 caracteres', confirmButtonColor: '#ffd700' });
        return;
    }
    
    // Validar frecuencia
    if (!frecuencia) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'La frecuencia es requerida', confirmButtonColor: '#ffd700' });
        return;
    }
    if (frecuencia.length > 50) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'La frecuencia no puede exceder 50 caracteres', confirmButtonColor: '#ffd700' });
        return;
    }
    
    // Validar requerimientos especiales (opcional)
    if (requerimientosEspeciales && requerimientosEspeciales.length > 255) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'Los requerimientos especiales no pueden exceder 255 caracteres', confirmButtonColor: '#ffd700' });
        return;
    }
    
    const datos = {
        nombreDieta: nombreDieta,
        alimentoTipo: alimentoTipo,
        alimentoVolumen: alimentoVolumen,
        frecuencia: frecuencia,
        requerimientosEspeciales: requerimientosEspeciales || null
    };
    
    try {
        const response = await fetch(`${API_BASE}/api/dietas`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(datos)
        });
        const data = await response.json();
        if (data.success) {
            Swal.fire({ icon: 'success', title: 'Éxito', text: 'Dieta creada exitosamente', confirmButtonColor: '#ffd700', timer: 2000 });
            cerrarModal();
            cargarDietas();
        } else {
            Swal.fire({ icon: 'error', title: 'Error', text: data.error, confirmButtonColor: '#ffd700' });
        }
    } catch (error) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'Error al guardar la dieta', confirmButtonColor: '#ffd700' });
    }
}

async function editarDieta(id) {
    try {
        const response = await fetch(`${API_BASE}/api/dietas?id=${id}`);
        const data = await response.json();
        
        if (data.success && data.data) {
            const dieta = data.data;
            const modal = document.getElementById('modal');
            const modalBody = document.getElementById('modalBody');
            
            modalBody.innerHTML = `
                <h2>✏️ Editar Dieta</h2>
                <form>
                    <div class="form-group">
                        <label>Nombre de la dieta:</label>
                        <input type="text" id="nombreDieta" value="${escapeHtml(dieta.nombreDieta)}" required>
                        <small style="color: #ffd700; font-size: 11px;">Solo letras, espacios y acentos.</small>
                    </div>
                    <div class="form-group">
                        <label>Tipo de alimento:</label>
                        <input type="text" id="alimentoTipo" value="${escapeHtml(dieta.alimentoTipo)}" required>
                        <small style="color: #ffd700; font-size: 11px;">Describe los alimentos que consume.</small>
                    </div>
                    <div class="form-group">
                        <label>Volumen:</label>
                        <input type="text" id="alimentoVolumen" value="${escapeHtml(dieta.alimentoVolumen)}" required>
                        <small style="color: #ffd700; font-size: 11px;">Ej: 7 Kilogramos, 2.5 kg</small>
                    </div>
                    <div class="form-group">
                        <label>Frecuencia:</label>
                        <input type="text" id="frecuencia" value="${escapeHtml(dieta.frecuencia)}" required>
                        <small style="color: #ffd700; font-size: 11px;">Ej: 2 veces al día, Diaria</small>
                    </div>
                    <div class="form-group">
                        <label>Requerimientos especiales (opcional):</label>
                        <textarea id="requerimientosEspeciales" rows="3">${escapeHtml(dieta.requerimientosEspeciales || '')}</textarea>
                    </div>
                    <div class="form-actions">
                        <button type="button" class="btn-primary" onclick="actualizarDieta(${id})">Actualizar</button>
                        <button type="button" class="btn-danger" onclick="cerrarModal()">Cancelar</button>
                    </div>
                </form>
            `;
            modal.style.display = 'block';
        }
    } catch (error) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'Error al cargar la dieta', confirmButtonColor: '#ffd700' });
    }
}

async function actualizarDieta(id) {
    const nombreDieta = document.getElementById('nombreDieta').value.trim();
    const alimentoTipo = document.getElementById('alimentoTipo').value.trim();
    const alimentoVolumen = document.getElementById('alimentoVolumen').value.trim();
    const frecuencia = document.getElementById('frecuencia').value.trim();
    const requerimientosEspeciales = document.getElementById('requerimientosEspeciales').value.trim();
    
    const soloLetrasRegex = /^[a-zA-ZáéíóúÁÉÍÓÚñÑ\s]{2,50}$/;
    
    // Validar nombre de la dieta
    if (!nombreDieta) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'El nombre de la dieta es requerido', confirmButtonColor: '#ffd700' });
        return;
    }
    if (!soloLetrasRegex.test(nombreDieta)) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'El nombre solo puede contener letras, espacios, Ñ y acentos.', confirmButtonColor: '#ffd700' });
        return;
    }
    if (nombreDieta.length < 3) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'El nombre debe tener al menos 3 caracteres', confirmButtonColor: '#ffd700' });
        return;
    }
    
    // Validar tipo de alimento
    if (!alimentoTipo) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'El tipo de alimento es requerido', confirmButtonColor: '#ffd700' });
        return;
    }
    if (alimentoTipo.length < 3) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'El tipo de alimento debe tener al menos 3 caracteres', confirmButtonColor: '#ffd700' });
        return;
    }
    
    // Validar volumen
    if (!alimentoVolumen) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'El volumen de alimento es requerido', confirmButtonColor: '#ffd700' });
        return;
    }
    
    // Validar frecuencia
    if (!frecuencia) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'La frecuencia es requerida', confirmButtonColor: '#ffd700' });
        return;
    }
    
    const datos = {
        idDieta: id,
        nombreDieta: nombreDieta,
        alimentoTipo: alimentoTipo,
        alimentoVolumen: alimentoVolumen,
        frecuencia: frecuencia,
        requerimientosEspeciales: requerimientosEspeciales || null
    };
    
    try {
        const response = await fetch(`${API_BASE}/api/dietas`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(datos)
        });
        const data = await response.json();
        if (data.success) {
            Swal.fire({ icon: 'success', title: 'Éxito', text: 'Dieta actualizada exitosamente', confirmButtonColor: '#ffd700', timer: 2000 });
            cerrarModal();
            cargarDietas();
        } else {
            Swal.fire({ icon: 'error', title: 'Error', text: data.error, confirmButtonColor: '#ffd700' });
        }
    } catch (error) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'Error al actualizar la dieta', confirmButtonColor: '#ffd700' });
    }
}

function eliminarDieta(id) {
    Swal.fire({
        title: '¿Eliminar dieta?',
        text: 'Esta acción no se puede deshacer',
        icon: 'warning',
        showCancelButton: true,
        confirmButtonColor: '#d33',
        cancelButtonColor: '#3085d6',
        confirmButtonText: 'Sí, eliminar',
        cancelButtonText: 'Cancelar'
    }).then(async (result) => {
        if (result.isConfirmed) {
            try {
                const response = await fetch(`${API_BASE}/api/dietas?id=${id}`, { method: 'DELETE' });
                const data = await response.json();
                if (data.success) {
                    Swal.fire({ icon: 'success', title: 'Eliminada', text: 'Dieta eliminada exitosamente', confirmButtonColor: '#ffd700', timer: 2000 });
                    cargarDietas();
                } else {
                    Swal.fire({ icon: 'error', title: 'Error', text: data.error, confirmButtonColor: '#ffd700' });
                }
            } catch (error) {
                Swal.fire({ icon: 'error', title: 'Error', text: 'Error al eliminar', confirmButtonColor: '#ffd700' });
            }
        }
    });
}

// ==================== ALERTAS ====================
async function cargarAlertas() {
    try {
        const response = await fetch(`${API_BASE}/api/alertas`);
        const data = await response.json();
        if (data.success && data.data) {
            alertasData = data.data;
            renderizarAlertas(alertasData);
        }
    } catch (error) {
        console.error('Error:', error);
    }
}

function renderizarAlertas(alertas) {
    const grid = document.getElementById('alertasGrid');
    if (!alertas || alertas.length === 0) {
        grid.innerHTML = '<div class="loading">No hay alertas</div>';
        return;
    }
    grid.innerHTML = alertas.map(a => `
        <div class="alerta-card">
            <p><strong>🐾 Animal:</strong> ${a.nombreAnimal || 'N/A'}</p>
            <p><strong>📅 Fecha:</strong> ${new Date(a.fechaAlerta).toLocaleString()}</p>
            <p><strong>⚠️ Detalle:</strong> ${a.detalle}</p>
        </div>
    `).join('');
}

async function cargarAnimalesObservacion() {
    try {
        const response = await fetch(`${API_BASE}/api/dashboard`);
        const data = await response.json();
        if (data.success && data.data.animales_observacion) {
            const observacion = data.data.animales_observacion;
            const grid = document.getElementById('alertasGrid');
            if (observacion.length === 0) {
                grid.innerHTML = '<div class="loading">No hay animales en observación</div>';
                return;
            }
            grid.innerHTML = observacion.map(a => `
                <div class="alerta-card critico">
                    <p><strong>🐾 Nombre:</strong> ${a.nombre || 'Sin nombre'}</p>
                    <p><strong>🏥 Estado:</strong> ${a.estado_salud}</p>
                </div>
            `).join('');
        }
    } catch (error) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'No se pudieron cargar los animales en observación', confirmButtonColor: '#ffd700' });
    }
}

async function registrarAlerta(idAnimal, nombreAnimal) {
    const { value: detalle } = await Swal.fire({
        title: `Registrar alerta para ${nombreAnimal}`,
        input: 'textarea',
        inputLabel: 'Detalle de la alerta médica:',
        inputPlaceholder: 'Escribe aquí el motivo de la alerta...',
        showCancelButton: true,
        confirmButtonText: 'Registrar',
        cancelButtonText: 'Cancelar',
        confirmButtonColor: '#ffd700'
    });
    
    if (detalle) {
        try {
            const response = await fetch(`${API_BASE}/api/alertas`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ idAnimal, detalle })
            });
            const data = await response.json();
            if (data.success) {
                Swal.fire({ icon: 'success', title: 'Registrada', text: 'Alerta médica registrada exitosamente', confirmButtonColor: '#ffd700', timer: 2000 });
                cargarAlertas();
            } else {
                Swal.fire({ icon: 'error', title: 'Error', text: data.error, confirmButtonColor: '#ffd700' });
            }
        } catch (error) {
            Swal.fire({ icon: 'error', title: 'Error', text: 'Error al registrar la alerta', confirmButtonColor: '#ffd700' });
        }
    }
}

// ==================== DASHBOARD ====================
async function cargarDashboard() {
    try {
        document.getElementById('totalEspeciesDash').textContent = especiesData.length;
        document.getElementById('totalAnimalesDash').textContent = animalesData.length;
        document.getElementById('totalHabitatsDash').textContent = habitatsData.length;
        
        const clases = new Set(especiesData.map(e => e.nombreClase));
        document.getElementById('totalClasesDash').textContent = clases.size;
        
        const response = await fetch(`${API_BASE}/api/dashboard`);
        const data = await response.json();
        
        if (data.success) {
            if (data.data.ocupacion_ecosistemas) renderizarOcupacion(data.data.ocupacion_ecosistemas);
            if (data.data.arbol_taxonomico) renderizarArbolTaxonomico(data.data.arbol_taxonomico);
        }
    } catch (error) {
        console.error('Error:', error);
    }
}

function renderizarOcupacion(ocupacion) {
    const container = document.getElementById('ocupacionEcosistemas');
    if (!ocupacion || ocupacion.length === 0) {
        container.innerHTML = '<p>No hay datos</p>';
        return;
    }
    container.innerHTML = ocupacion.map(item => {
        const porcentaje = (item.total_animales / item.capacidad_maxima) * 100;
        return `<div class="ocupacion-item"><strong>${item.tipo_ecosistema}</strong> ${item.total_animales}/${item.capacidad_maxima}<div class="ocupacion-bar" style="width: ${porcentaje}%"></div></div>`;
    }).join('');
}

function renderizarArbolTaxonomico(arbol) {
    const container = document.getElementById('arbolTaxonomico');
    if (!arbol || arbol.length === 0) {
        container.innerHTML = '<p>No hay datos</p>';
        return;
    }
    const porClase = {};
    arbol.forEach(item => {
        if (!porClase[item.Clase]) porClase[item.Clase] = {};
        if (!porClase[item.Clase][item.Familia]) porClase[item.Clase][item.Familia] = [];
        porClase[item.Clase][item.Familia].push(item.Especie);
    });
    let html = '';
    for (const [clase, familias] of Object.entries(porClase)) {
        html += `<details><summary><strong>📚 ${clase}</strong></summary>`;
        for (const [familia, especies] of Object.entries(familias)) {
            html += `<details><summary>👪 ${familia}</summary><ul>${especies.map(e => `<li>${e}</li>`).join('')}</ul></details>`;
        }
        html += `</details>`;
    }
    container.innerHTML = html;
}

function actualizarDashboard() {
    cargarDashboard();
    Swal.fire({ icon: 'success', title: 'Actualizado', text: 'Dashboard actualizado correctamente', confirmButtonColor: '#ffd700', timer: 2000 });
}
