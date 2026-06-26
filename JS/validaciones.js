// ==================== VALIDACIONES FRONTEND ====================

// Expresiones regulares más estrictas
const regex = {
    // SOLO letras, espacios, ñ, acentos - NADA de números ni símbolos
    soloLetras: /^[a-zA-ZáéíóúÁÉÍÓÚñÑ\s]{2,100}$/,
    
    // Para nombre científico: letras, números, espacios, puntos, comas, guiones
    letrasNumeros: /^[a-zA-Z0-9áéíóúÁÉÍÓÚñÑ\s\.,\-\(\)]{2,150}$/,
    
    // Para URL
    url: /^(https?:\/\/)?([\da-z\.-]+)\.([a-z\.]{2,6})([\/\w \.-]*)*\/?$/,
    
    // Fecha
    fecha: /^\d{4}-\d{2}-\d{2}$/,
    
    // Solo números
    numero: /^\d+$/,
    
    // Para ecosistemas y países (solo letras y espacios)
    soloLetrasYEspacios: /^[a-zA-ZáéíóúÁÉÍÓÚñÑ\s]{2,50}$/,
    
    // Para clima (letras, espacios y coma)
    clima: /^[a-zA-ZáéíóúÁÉÍÓÚñÑ\s,]{2,40}$/
};

// Mensajes de error
const mensajesError = {
    requerido: 'Este campo es requerido',
    soloLetras: 'Solo se permiten letras, espacios, Ñ y acentos. No se permiten números ni símbolos',
    soloLetrasYEspacios: 'Solo se permiten letras y espacios',
    letrasNumeros: 'Solo letras, números, espacios, puntos, comas y guiones',
    url: 'Ingrese una URL válida (ej: https://... o http://...)',
    fecha: 'Formato de fecha inválido (YYYY-MM-DD)',
    numero: 'Debe ser un número válido',
    numeroPositivo: 'Debe ser un número mayor a 0',
    capacidad: 'La capacidad debe ser entre 1 y 500',
    longitudMin: (min) => `Debe tener al menos ${min} caracteres`,
    longitudMax: (max) => `No puede exceder ${max} caracteres`,
    seleccion: 'Debe seleccionar una opción válida',
    sexo: 'El sexo debe ser M (Macho) o F (Hembra)',
    estadoSalud: 'Estado de salud inválido',
    sinSimbolos: 'No se permiten símbolos especiales (@, #, $, %, &, *, +, =, etc.)'
};

// ==================== VALIDACIONES ESPECÍFICAS ====================

// Validar Especie
function validarEspecie(datos) {
    const errores = [];
    
    // Nombre común - SOLO LETRAS
    if (!datos.nombreComun || datos.nombreComun.trim() === '') {
        errores.push({ campo: 'nombreComun', mensaje: mensajesError.requerido });
    } else if (!regex.soloLetras.test(datos.nombreComun)) {
        errores.push({ campo: 'nombreComun', mensaje: mensajesError.soloLetras });
    } else if (datos.nombreComun.length < 2) {
        errores.push({ campo: 'nombreComun', mensaje: mensajesError.longitudMin(2) });
    } else if (datos.nombreComun.length > 100) {
        errores.push({ campo: 'nombreComun', mensaje: mensajesError.longitudMax(100) });
    }
    
    // Verificar que no tenga símbolos raros
    const simbolosRaros = /[!@#$%^&*()_+\=\[\]{};':"\\|,.<>\/?0-9]/;
    if (datos.nombreComun && simbolosRaros.test(datos.nombreComun)) {
        errores.push({ campo: 'nombreComun', mensaje: mensajesError.sinSimbolos });
    }
    
    // Nombre científico - permite más caracteres
    if (!datos.nombreCientifico || datos.nombreCientifico.trim() === '') {
        errores.push({ campo: 'nombreCientifico', mensaje: mensajesError.requerido });
    } else if (!regex.letrasNumeros.test(datos.nombreCientifico)) {
        errores.push({ campo: 'nombreCientifico', mensaje: mensajesError.letrasNumeros });
    } else if (datos.nombreCientifico.length < 3) {
        errores.push({ campo: 'nombreCientifico', mensaje: mensajesError.longitudMin(3) });
    } else if (datos.nombreCientifico.length > 150) {
        errores.push({ campo: 'nombreCientifico', mensaje: mensajesError.longitudMax(150) });
    }
    
    // Familia - SOLO LETRAS
    if (datos.nombreFamilia && datos.nombreFamilia.trim() !== '') {
        if (!regex.soloLetras.test(datos.nombreFamilia)) {
            errores.push({ campo: 'nombreFamilia', mensaje: mensajesError.soloLetras });
        } else if (datos.nombreFamilia.length > 80) {
            errores.push({ campo: 'nombreFamilia', mensaje: mensajesError.longitudMax(80) });
        }
    }
    
    // Clase - SOLO LETRAS
    if (datos.nombreClase && datos.nombreClase.trim() !== '') {
        if (!regex.soloLetras.test(datos.nombreClase)) {
            errores.push({ campo: 'nombreClase', mensaje: mensajesError.soloLetras });
        } else if (datos.nombreClase.length > 50) {
            errores.push({ campo: 'nombreClase', mensaje: mensajesError.longitudMax(50) });
        }
    }
    
    // Procedencia - SOLO LETRAS Y ESPACIOS
    if (datos.procedencia && datos.procedencia.trim() !== '') {
        if (!regex.soloLetrasYEspacios.test(datos.procedencia)) {
            errores.push({ campo: 'procedencia', mensaje: mensajesError.soloLetrasYEspacios });
        } else if (datos.procedencia.length > 100) {
            errores.push({ campo: 'procedencia', mensaje: mensajesError.longitudMax(100) });
        }
    }
    
    return { valido: errores.length === 0, errores };
}

// Validar Animal - MÁS ESTRICTO PARA NOMBRE
function validarAnimal(datos) {
    const errores = [];
    
    // Nombre del animal - SOLO LETRAS, ESPACIOS, Ñ, ACENTOS - NADA DE NÚMEROS NI SÍMBOLOS
    if (!datos.nombre || datos.nombre.trim() === '') {
        errores.push({ campo: 'nombre', mensaje: mensajesError.requerido });
    } else {
        // Validar que solo tenga letras, espacios, ñ y acentos
        const soloLetrasRegex = /^[a-zA-ZáéíóúÁÉÍÓÚñÑ\s]{2,50}$/;
        if (!soloLetrasRegex.test(datos.nombre)) {
            errores.push({ campo: 'nombre', mensaje: 'El nombre solo puede contener letras, espacios, Ñ y acentos. No se permiten números ni símbolos.' });
        }
        
        // Verificar símbolos prohibidos
        const simbolosProhibidos = /[0-9!@#$%^&*()_+\=\[\]{};':"\\|,.<>\/?]/;
        if (simbolosProhibidos.test(datos.nombre)) {
            errores.push({ campo: 'nombre', mensaje: 'No se permiten números ni símbolos especiales en el nombre.' });
        }
        
        if (datos.nombre.length < 2) {
            errores.push({ campo: 'nombre', mensaje: mensajesError.longitudMin(2) });
        }
        if (datos.nombre.length > 50) {
            errores.push({ campo: 'nombre', mensaje: mensajesError.longitudMax(50) });
        }
    }
    
    // Especie ID
    if (!datos.idEspecie || datos.idEspecie <= 0) {
        errores.push({ campo: 'idEspecie', mensaje: mensajesError.seleccion });
    }
    
    // Sexo
    if (!datos.sexo || (datos.sexo !== 'M' && datos.sexo !== 'F')) {
        errores.push({ campo: 'sexo', mensaje: mensajesError.sexo });
    }
    
    // Fecha de nacimiento (opcional pero válida si se ingresa)
    if (datos.fechaNacimiento && datos.fechaNacimiento !== '') {
        if (!regex.fecha.test(datos.fechaNacimiento)) {
            errores.push({ campo: 'fechaNacimiento', mensaje: mensajesError.fecha });
        } else {
            const fecha = new Date(datos.fechaNacimiento);
            const hoy = new Date();
            if (fecha > hoy) {
                errores.push({ campo: 'fechaNacimiento', mensaje: 'La fecha no puede ser futura' });
            }
            const fechaMinima = new Date(1900, 0, 1);
            if (fecha < fechaMinima) {
                errores.push({ campo: 'fechaNacimiento', mensaje: 'La fecha es demasiado antigua' });
            }
        }
    }
    
    // Estado de salud
    const estadosValidos = ['Excelente', 'Bueno', 'Regular', 'En observación', 'Crítico'];
    if (!datos.estadoSalud || !estadosValidos.includes(datos.estadoSalud)) {
        errores.push({ campo: 'estadoSalud', mensaje: mensajesError.estadoSalud });
    }
    
    // URL de imagen (opcional)
    if (datos.urlImagen && datos.urlImagen.trim() !== '') {
        if (!regex.url.test(datos.urlImagen)) {
            errores.push({ campo: 'urlImagen', mensaje: mensajesError.url });
        }
    }
    
    return { valido: errores.length === 0, errores };
}

// Validar Hábitat
function validarHabitat(datos) {
    const errores = [];
    
    // Nombre del hábitat - SOLO LETRAS
    if (!datos.nombreHabitat || datos.nombreHabitat.trim() === '') {
        errores.push({ campo: 'nombreHabitat', mensaje: mensajesError.requerido });
    } else if (!regex.soloLetras.test(datos.nombreHabitat)) {
        errores.push({ campo: 'nombreHabitat', mensaje: mensajesError.soloLetras });
    } else if (datos.nombreHabitat.length > 50) {
        errores.push({ campo: 'nombreHabitat', mensaje: mensajesError.longitudMax(50) });
    }
    
    // Tipo de ecosistema - SOLO LETRAS
    if (!datos.tipoEcosistema || datos.tipoEcosistema.trim() === '') {
        errores.push({ campo: 'tipoEcosistema', mensaje: mensajesError.requerido });
    } else if (!regex.soloLetras.test(datos.tipoEcosistema)) {
        errores.push({ campo: 'tipoEcosistema', mensaje: mensajesError.soloLetras });
    } else if (datos.tipoEcosistema.length > 50) {
        errores.push({ campo: 'tipoEcosistema', mensaje: mensajesError.longitudMax(50) });
    }
    
    // País de origen - SOLO LETRAS Y ESPACIOS
    if (!datos.paisOrigen || datos.paisOrigen.trim() === '') {
        errores.push({ campo: 'paisOrigen', mensaje: mensajesError.requerido });
    } else if (!regex.soloLetrasYEspacios.test(datos.paisOrigen)) {
        errores.push({ campo: 'paisOrigen', mensaje: mensajesError.soloLetrasYEspacios });
    } else if (datos.paisOrigen.length > 60) {
        errores.push({ campo: 'paisOrigen', mensaje: mensajesError.longitudMax(60) });
    }
    
    // Clima
    if (!datos.clima || datos.clima.trim() === '') {
        errores.push({ campo: 'clima', mensaje: mensajesError.requerido });
    } else if (!regex.clima.test(datos.clima)) {
        errores.push({ campo: 'clima', mensaje: mensajesError.soloLetrasYEspacios });
    } else if (datos.clima.length > 40) {
        errores.push({ campo: 'clima', mensaje: mensajesError.longitudMax(40) });
    }
    
    // Capacidad máxima
    if (!datos.capacidadMaxima || datos.capacidadMaxima <= 0) {
        errores.push({ campo: 'capacidadMaxima', mensaje: mensajesError.numeroPositivo });
    } else if (!regex.numero.test(datos.capacidadMaxima.toString())) {
        errores.push({ campo: 'capacidadMaxima', mensaje: mensajesError.numero });
    } else if (datos.capacidadMaxima > 500) {
        errores.push({ campo: 'capacidadMaxima', mensaje: mensajesError.capacidad });
    }
    
    return { valido: errores.length === 0, errores };
}

// Validar Dieta
function validarDieta(datos) {
    const errores = [];
    
    // Nombre de la dieta - SOLO LETRAS
    if (!datos.nombreDieta || datos.nombreDieta.trim() === '') {
        errores.push({ campo: 'nombreDieta', mensaje: mensajesError.requerido });
    } else if (!regex.soloLetras.test(datos.nombreDieta)) {
        errores.push({ campo: 'nombreDieta', mensaje: mensajesError.soloLetras });
    } else if (datos.nombreDieta.length > 50) {
        errores.push({ campo: 'nombreDieta', mensaje: mensajesError.longitudMax(50) });
    }
    
    // Tipo de alimento - permite letras, números, espacios y coma
    const alimentoRegex = /^[a-zA-ZáéíóúÁÉÍÓÚñÑ\s,]{2,100}$/;
    if (!datos.alimentoTipo || datos.alimentoTipo.trim() === '') {
        errores.push({ campo: 'alimentoTipo', mensaje: mensajesError.requerido });
    } else if (!alimentoRegex.test(datos.alimentoTipo)) {
        errores.push({ campo: 'alimentoTipo', mensaje: 'Solo se permiten letras, espacios y comas' });
    } else if (datos.alimentoTipo.length > 100) {
        errores.push({ campo: 'alimentoTipo', mensaje: mensajesError.longitudMax(100) });
    }
    
    // Volumen de alimento
    if (!datos.alimentoVolumen || datos.alimentoVolumen.trim() === '') {
        errores.push({ campo: 'alimentoVolumen', mensaje: mensajesError.requerido });
    } else if (datos.alimentoVolumen.length > 50) {
        errores.push({ campo: 'alimentoVolumen', mensaje: mensajesError.longitudMax(50) });
    }
    
    // Frecuencia
    if (!datos.frecuencia || datos.frecuencia.trim() === '') {
        errores.push({ campo: 'frecuencia', mensaje: mensajesError.requerido });
    } else if (datos.frecuencia.length > 30) {
        errores.push({ campo: 'frecuencia', mensaje: mensajesError.longitudMax(30) });
    }
    
    // Requerimientos especiales (opcional)
    if (datos.requerimientosEspeciales && datos.requerimientosEspeciales.length > 255) {
        errores.push({ campo: 'requerimientosEspeciales', mensaje: mensajesError.longitudMax(255) });
    }
    
    return { valido: errores.length === 0, errores };
}

// Función para mostrar errores de validación con SweetAlert
function mostrarErroresValidacion(errores, titulo = 'Error de validación') {
    let mensaje = '';
    errores.forEach(error => {
        const campoNombre = {
            'nombreComun': 'Nombre común',
            'nombreCientifico': 'Nombre científico',
            'nombreFamilia': 'Familia',
            'nombreClase': 'Clase',
            'procedencia': 'Procedencia',
            'nombre': 'Nombre del animal',
            'idEspecie': 'Especie',
            'sexo': 'Sexo',
            'fechaNacimiento': 'Fecha de nacimiento',
            'estadoSalud': 'Estado de salud',
            'urlImagen': 'URL de imagen',
            'nombreHabitat': 'Nombre del hábitat',
            'tipoEcosistema': 'Tipo de ecosistema',
            'paisOrigen': 'País de origen',
            'clima': 'Clima',
            'capacidadMaxima': 'Capacidad máxima',
            'nombreDieta': 'Nombre de la dieta',
            'alimentoTipo': 'Tipo de alimento',
            'alimentoVolumen': 'Volumen de alimento',
            'frecuencia': 'Frecuencia',
            'requerimientosEspeciales': 'Requerimientos especiales'
        };
        const campo = campoNombre[error.campo] || error.campo;
        mensaje += `❌ ${campo}: ${error.mensaje}\n`;
    });
    
    Swal.fire({
        icon: 'error',
        title: titulo,
        text: mensaje,
        confirmButtonColor: '#ffd700',
        confirmButtonText: 'Entendido'
    });
}

// Función para mostrar éxito
function mostrarExito(mensaje, titulo = 'Éxito') {
    Swal.fire({
        icon: 'success',
        title: titulo,
        text: mensaje,
        confirmButtonColor: '#ffd700',
        timer: 2000,
        showConfirmButton: true
    });
}

// Función para mostrar error general
function mostrarError(mensaje, titulo = 'Error') {
    Swal.fire({
        icon: 'error',
        title: titulo,
        text: mensaje,
        confirmButtonColor: '#ffd700'
    });
}

// Exportar funciones
if (typeof window !== 'undefined') {
    window.validarEspecie = validarEspecie;
    window.validarAnimal = validarAnimal;
    window.validarHabitat = validarHabitat;
    window.validarDieta = validarDieta;
    window.mostrarErroresValidacion = mostrarErroresValidacion;
    window.mostrarExito = mostrarExito;
    window.mostrarError = mostrarError;
    window.mensajesError = mensajesError;
    window.regex = regex;
}