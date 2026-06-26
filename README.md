# Sistema de Gestión del Zoológico
 
![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Jakarta EE](https://img.shields.io/badge/Jakarta%20EE-Servlets-orange?style=for-the-badge)
![MySQL](https://img.shields.io/badge/MySQL-005C84?style=for-the-badge&logo=mysql&logoColor=white)
![HTML5](https://img.shields.io/badge/HTML5-E34F26?style=for-the-badge&logo=html5&logoColor=white)
![CSS3](https://img.shields.io/badge/CSS3-1572B6?style=for-the-badge&logo=css3&logoColor=white)
![JavaScript](https://img.shields.io/badge/JavaScript-F7DF1E?style=for-the-badge&logo=javascript&logoColor=black)
![Gson](https://img.shields.io/badge/Gson-JSON-blue?style=for-the-badge)
![SweetAlert2](https://img.shields.io/badge/SweetAlert2-UI%20Alerts-ff69b4?style=for-the-badge)
![Apache Tomcat](https://img.shields.io/badge/Apache%20Tomcat-F8DC75?style=for-the-badge&logo=apachetomcat&logoColor=black)
 
> **Proyecto ganador del PRIMER LUGAR en ExpoESCOM 2026**, Escuela Superior de Cómputo (ESCOM) del Instituto Politécnico Nacional (IPN).
 
Sistema web completo para la administración integral de un zoológico: especies, animales, hábitats, dietas y alertas médicas, con un panel de control (dashboard) estadístico.
 
---
 
## Descripción
 
El sistema permite a los administradores de un zoológico gestionar de forma centralizada toda la información biológica y operativa de los animales bajo su resguardo, incluyendo:
 
- Clasificación taxonómica (clase, familia, especie)
- Registro y seguimiento individual de animales
- Asignación de hábitats con control de capacidad máxima
- Gestión de dietas y planes alimenticios
- Alertas médicas automáticas ante cambios en el estado de salud
- Dashboard con estadísticas y visualización de ocupación de ecosistemas y árbol taxonómico
---
 
## Arquitectura
 
El proyecto sigue una arquitectura de 3 capas, típica de aplicaciones Java EE:
 
```
┌─────────────────────┐
│   Frontend (Web)     │  HTML5 + CSS3 + JavaScript (Vanilla) + SweetAlert2
└──────────┬───────────┘
           │ REST (JSON)
┌──────────▼───────────┐
│  Backend (Servlets)   │  Java Servlets (Jakarta EE) + DAO + Modelos + Validador
└──────────┬───────────┘
           │ JDBC
┌──────────▼───────────┐
│   Base de Datos       │  MySQL (Vistas, Procedimientos, Triggers)
└───────────────────────┘
```
 
---
 
## Tecnologías utilizadas
 
| Capa | Tecnología |
|------|------------|
| Frontend | HTML5, CSS3, JavaScript (Vanilla), SweetAlert2 |
| Backend | Java, Jakarta Servlets, Gson, JDBC |
| Base de datos | MySQL (DDL, Vistas, Stored Procedures, Triggers) |
| Servidor de aplicaciones | Apache Tomcat (Jakarta EE) |
| Build / IDE | Apache NetBeans (proyecto Ant) |
| Empaquetado | WAR (Java EE) — ver `MANIFEST.MF` |
 
---
 
## Estructura del proyecto
 
```
├── index.html                  # Vista principal (SPA con secciones)
├── CSS/
│   └── styles.css              # Estilos generales de la interfaz
├── JS/
│   ├── app.js                  # Lógica de la interfaz y consumo de la API
│   └── validaciones.js         # Validaciones de formularios en frontend
├── src/.../servlet/
│   ├── EspeciesServlet.java        # CRUD de especies
│   ├── AnimalesServlet.java        # CRUD de animales
│   ├── HabitatServlet.java         # CRUD de hábitats
│   ├── DietaServlet.java           # CRUD de dietas
│   ├── RegistroAnimalServlet.java  # Registro seguro de animales (valida capacidad)
│   ├── ActualizarDietaServlet.java # Actualización masiva de dieta por especie
│   ├── AlertasServlet.java         # Consulta/registro de alertas médicas
│   ├── FichaTecnicaServlet.java    # Ficha técnica completa de un animal
│   ├── DashboardServlet.java       # Datos agregados para el dashboard
│   └── StatsServlet.java           # Estadísticas generales
├── src/.../model/
│   ├── Animal.java                 # Modelo de animal
│   ├── Especie.java                # Modelo de especie (con datos de JOIN)
│   ├── Dieta.java                  # Modelo de dieta
│   ├── Habitat.java                # Modelo de hábitat
│   ├── ClaseTaxonomica.java        # Modelo de clase taxonómica
│   ├── FamiliaTaxonomica.java      # Modelo de familia taxonómica
│   ├── ArbolTaxonomico.java        # Modelo para el árbol taxonómico (dashboard)
│   ├── OcupacionEcosistema.java    # Modelo de ocupación/capacidad de ecosistemas
│   └── LogAlertaMedica.java        # Modelo de alertas médicas
├── src/.../dao/
│   ├── AnimalDAO.java                # Acceso a datos de animales (CRUD)
│   ├── EspecieDAO.java                # Acceso a datos de especies (con JOINs a familia/clase/hábitat/dieta)
│   ├── HabitatDAO.java                # Acceso a datos de hábitats y cálculo de capacidad disponible
│   ├── DietaDAO.java                  # Acceso a datos de dietas
│   ├── ClaseTaxonomicaDAO.java        # Acceso a datos de clases taxonómicas
│   ├── FamiliaTaxonomicaDAO.java      # Acceso a datos de familias taxonómicas
│   └── LogAlertaMedicaDAO.java        # Acceso a datos de alertas médicas
├── src/.../validaciones/
│   └── Validador.java               # Validaciones de backend (espejo de validaciones.js)
├── src/.../db/
│   └── DatabaseConnection.java      # Conexión JDBC a MySQL
├── zoologico.sql                # Script de base de datos (DDL, vistas, SPs, triggers)
├── nbproject/                    # Configuración del proyecto NetBeans (Ant)
│   ├── project.xml
│   ├── project.properties
│   ├── genfiles.properties
│   ├── private/private.properties
│   ├── build-impl.xml
│   └── ant-deploy.xml
├── META-INF/context.xml         # Configuración de contexto/recursos del servidor
└── META-INF/MANIFEST.MF         # Manifiesto del WAR
```
 
---
 
## Base de datos
 
### Tablas principales
- `CLASE_TAXONOMICA`, `FAMILIA_TAXONOMICA`, `ESPECIE`, `ANIMAL`
- `HABITAT`, `DIETA`
- `LOG_ALERTAS_MEDICAS`
### Vistas
- **`vista_fichas_tecnicas`** — Ficha completa de cada animal (especie, hábitat y dieta) para el frontend.
- **`vista_ocupacion_ecosistemas`** — Ocupación actual vs. capacidad máxima por tipo de ecosistema.
- **`vista_arbol_taxonomico`** — Jerarquía Clase → Familia → Especie.
### Procedimientos almacenados
- **`sp_RegistrarAnimal`** — Registra un animal validando que no se exceda la capacidad máxima del hábitat de su especie.
- **`sp_ActualizarDietaEspecie`** — Actualiza la dieta de todos los animales de una especie a la vez.
- **`sp_AnimalesEnObservacion`** — Devuelve animales con estado de salud distinto de "Excelente"/"Sano" (alertas).
### Triggers
- **`tg_ValidarUrlImagen_BEFORE`** — Obliga a que la URL de imagen del animal inicie con `http://` o `https://`.
- **`tg_AuditoriaSalud_AFTER`** — Registra automáticamente en `LOG_ALERTAS_MEDICAS` cuando un animal pasa a estado `Tratamiento`, `Crítico` o `En observación`.
---
 
## Capa de modelos (POJOs)
 
| Clase | Propósito |
|-------|-----------|
| `Animal` | Representa un animal individual, incluye datos heredados de su especie (nombre y nombre científico) |
| `Especie` | Representa una especie, con campos adicionales de JOIN (familia, clase, hábitat, dieta) |
| `Habitat` | Representa un hábitat con su capacidad máxima y datos ecológicos |
| `Dieta` | Representa un plan alimenticio (tipo, volumen, frecuencia, requerimientos) |
| `ClaseTaxonomica` / `FamiliaTaxonomica` | Jerarquía taxonómica |
| `ArbolTaxonomico` | DTO usado para mostrar el árbol Clase-Familia-Especie en el dashboard |
| `OcupacionEcosistema` | DTO que calcula disponibilidad y porcentaje de ocupación por ecosistema |
| `LogAlertaMedica` | Representa una alerta médica registrada para un animal |
 
---
 
## Validaciones
 
El sistema implementa **validación en dos capas** (defensa en profundidad):
 
- **Frontend (`validaciones.js`)**: expresiones regulares estrictas para nombres, fechas, URLs y rangos numéricos, con retroalimentación visual mediante SweetAlert2.
- **Backend (`Validador.java`)**: réplica de las reglas de validación del frontend usando `java.util.regex.Pattern`, garantizando que ningún dato inválido llegue a la base de datos aunque se evite el frontend.
---
 
## Capa de acceso a datos (DAO)
 
- **`DatabaseConnection.java`**: gestiona la conexión JDBC al esquema `zoo` en MySQL (driver `com.mysql.cj.jdbc.Driver`) y el cierre seguro de recursos (`Connection`, `Statement`, `ResultSet`).
- Los Servlets utilizan `PreparedStatement` para consultas parametrizadas y `CallableStatement` para invocar los procedimientos almacenados.
Cada entidad del dominio cuenta además con su propia clase DAO encargada de las operaciones CRUD contra MySQL mediante `PreparedStatement`:
 
| DAO | Responsabilidad |
|-----|------------------|
| `AnimalDAO` | CRUD de animales (obtener todos, por especie, por id, insertar, actualizar, eliminar) |
| `EspecieDAO` | CRUD de especies, incluyendo JOINs con familia, clase, hábitat y dieta para entregar datos completos al frontend |
| `HabitatDAO` | CRUD de hábitats y cálculo de capacidad disponible (`getCapacidadDisponible`) |
| `DietaDAO` | CRUD de dietas |
| `ClaseTaxonomicaDAO` | CRUD de clases taxonómicas |
| `FamiliaTaxonomicaDAO` | CRUD de familias taxonómicas, con JOIN a su clase y filtrado por clase (`obtenerPorClase`) |
| `LogAlertaMedicaDAO` | Consulta e inserción de alertas médicas, incluyendo JOIN con el nombre del animal |
 
Esta capa desacopla la lógica de los Servlets del acceso directo a la base de datos, centralizando las consultas SQL.
 
---
 
## Configuración del proyecto
 
El proyecto está organizado como una aplicación **NetBeans (Ant)** de tipo Java Web:
 
- **`nbproject/project.xml` / `project.properties`**: definición del proyecto, dependencias y librerías (Gson, conector JDBC de MySQL, Jakarta Servlet API).
- **`nbproject/build-impl.xml` / `ant-deploy.xml`**: scripts de compilación y despliegue generados por NetBeans/Ant.
- **`META-INF/context.xml`**: configuración de contexto de la aplicación en el servidor (Tomcat).
- **`META-INF/MANIFEST.MF`**: manifiesto del archivo WAR.
---
 
## Endpoints (API REST)
 
| Endpoint | Métodos | Descripción |
|----------|---------|--------------|
| `/api/especies` | GET, POST, PUT, DELETE | Gestión de especies |
| `/api/animales` | GET, PUT, DELETE | Gestión de animales |
| `/api/registrarAnimal` | POST | Registro de animal con validación de capacidad |
| `/api/habitats` | GET, POST, PUT, DELETE | Gestión de hábitats |
| `/api/dietas` | GET, POST, PUT, DELETE | Gestión de dietas |
| `/api/actualizarDieta` | POST | Actualiza dieta a nivel especie |
| `/api/alertas` | GET, POST | Alertas médicas por animal |
| `/api/ficha` | GET | Ficha técnica completa de un animal |
| `/api/dashboard` | GET | Datos del dashboard (observación, ocupación, árbol taxonómico) |
| `/api/stats` | GET | Estadísticas generales (totales y por clase) |
 
Todas las respuestas siguen el formato:
```json
{ "success": true, "data": { ... } }
```
o en caso de error:
```json
{ "success": false, "error": "mensaje" }
```
 
---
 
## Lógica del frontend (app.js)
 
`app.js` implementa el comportamiento de una SPA (Single Page Application) ligera, sin frameworks, consumiendo la API REST con `fetch`. Apunta al backend mediante:
 
```js
const API_BASE = '/ZooBD';
```
 
Características principales:
 
- **Carga inicial**: al disparar `DOMContentLoaded`, se cargan en paralelo especies, animales, hábitats, dietas, alertas y el dashboard.
- **Navegación por secciones**: `mostrarSeccion()` alterna entre las vistas (Especies, Animales, Hábitats, Dietas, Alertas, Dashboard) sin recargar la página.
- **Renderizado dinámico**: funciones `renderizar*()` construyen las tarjetas (cards) de cada entidad a partir de los datos obtenidos de la API.
- **Filtros en vivo**: `filtrarEspecies()`, `filtrarAnimales()`, etc., filtran los datos ya cargados en el cliente por texto y por categoría (clase, especie, estado de salud), sin hacer peticiones adicionales al servidor.
- **Modales CRUD**: `abrirModal*()` inyecta formularios dinámicos en el modal (`#modal` / `#modalBody`) para crear y editar especies, animales, hábitats y dietas.
- **Validación antes de enviar**: cada `guardar*()` invoca las funciones de `validaciones.js` (`validarEspecie`, `validarAnimal`, `validarHabitat`, `validarDieta`) antes de hacer la petición HTTP, mostrando los errores con `mostrarErroresValidacion`.
- **Confirmaciones y feedback**: todas las operaciones de eliminación usan diálogos de confirmación de SweetAlert2, y cada respuesta exitosa o fallida del API se notifica visualmente al usuario.
- **Alertas médicas**: `cargarAnimalesObservacion()` consulta `/api/dashboard` para listar animales fuera de estado óptimo, y `registrarAlerta()` permite registrar manualmente una nueva alerta para un animal específico.
- **Dashboard interactivo**:
  - `renderizarOcupacion()` dibuja barras de progreso con el porcentaje de ocupación de cada ecosistema respecto a su capacidad máxima.
  - `renderizarArbolTaxonomico()` construye un árbol colapsable (`<details>`/`<summary>`) con la jerarquía Clase → Familia → Especie.
  - `actualizarDashboard()` permite refrescar manualmente todas las estadísticas.
---
 
## Funcionalidades principales
 
- **Especies**: alta, edición, eliminación y búsqueda/filtrado por clase.
- **Animales**: alta con verificación automática de capacidad de hábitat, edición, eliminación y filtros por especie/estado de salud.
- **Hábitats**: gestión con control de capacidad máxima y datos de ecosistema/clima.
- **Dietas**: gestión de planes alimenticios y actualización masiva por especie.
- **Alertas médicas**: generación automática vía trigger y panel de animales en observación.
- **Dashboard**: estadísticas generales, ocupación de ecosistemas y árbol taxonómico.
- **Validaciones**: reglas estrictas duplicadas en frontend y backend para garantizar integridad de datos.
---
 
## Instalación y despliegue
 
1. **Base de datos**: ejecutar `zoologico.sql` en un servidor MySQL para crear el esquema, vistas, procedimientos y triggers.
2. **Backend**: compilar y desplegar los Servlets en un servidor compatible con Jakarta EE (p. ej. Apache Tomcat 10+), configurando la conexión a la base de datos en `DatabaseConnection.java` (URL, usuario y contraseña).
3. **Frontend**: los archivos `index.html`, `CSS/styles.css` y `JS/` se sirven desde el mismo contexto del WAR (carpeta `webapp`).
4. Acceder a la aplicación desde el navegador en la URL del despliegue (ej. `http://localhost:8080/ZooBD/`). El contexto `ZooBD` debe coincidir con la constante `API_BASE` definida en `app.js`.
---
 
## Reconocimiento
 
Este proyecto fue desarrollado como parte de las actividades académicas de la **Escuela Superior de Cómputo (ESCOM) del Instituto Politécnico Nacional (IPN)** y obtuvo el **Primer Lugar en ExpoESCOM 2026**.
 
---
 
## Autor
 
**Marco André García Carballo**
