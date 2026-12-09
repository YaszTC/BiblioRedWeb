# BiblioRed Web — Java Servlets + JSP

Evidencia **GA7-220501096-AA2-EV02** — Módulos de software codificados y probados.
Aprendiz: Brayan Sebastian Correa Juyar — ADSO, ficha 3186643 — SENA.

Codificación en Java web de **todos los módulos** del proyecto formativo BiblioRed (sistema de gestión
de bibliotecas). Es la misma aplicación de la versión PHP, con las mismas pantallas, estilos, logo e iconos
(carpeta `Assets`), ahora construida con **servlets, formularios HTML con GET y POST, y JSP**.
Trabaja sobre la misma base de datos `bibliored` (`bibliored.sql`), sin modificarla.

## Módulos

| Menú | Servlet | URL | Pestañas y funciones |
|---|---|---|---|
| Ingreso | `LoginServlet`, `SalirServlet` | `/login`, `/salir` | Iniciar sesión, crear cuenta del personal, cerrar sesión |
| Logo (inicio) | `InicioServlet` | `/inicio` | Tarjetas de resumen, próximos vencimientos, libros con pocas unidades |
| Selector de sucursal | `SucursalActualServlet` | `/sucursal-actual` | Sucursal de trabajo: allí se registran los préstamos nuevos |
| Consultas | `ConsultaServlet` | `/consultas` | Libros (filtro por categoría y detalle), préstamos y devoluciones, mora, clientes, proveedores |
| Clientes | `ClienteServlet` | `/clientes` | Clientes registrados (detalle, editar, eliminar), préstamos activos (filtro mora / al día, devolución), historial, nuevo préstamo |
| Inventario | `LibroServlet` | `/inventario` | Libros, stock bajo, no disponibles, entradas y salidas de unidades |
| Sucursales | `SucursalServlet` | `/sucursales` | Sucursales, préstamos por sucursal, personal por sucursal |
| Proveedores | `ProveedorServlet` | `/proveedores` | Proveedores, libros por proveedor |

## Formularios HTML con GET y POST

- **GET**: todo lo que solo consulta. Navegar entre módulos, abrir una pestaña (`?tab=activos`), los filtros
  (categoría, sucursal, proveedor, mora / al día), abrir el modal de editar (`?accion=editar&id=N`) y los detalles
  (`?accion=detalle&id=N`).
- **POST**: todo lo que modifica datos o es sensible. Iniciar sesión, crear cuenta, cerrar sesión, cambiar la
  sucursal de trabajo, registrar, actualizar, eliminar, prestar, devolver y registrar entradas o salidas.
- Después de cada POST el servlet redirige con GET (patrón **Post/Redirect/Get**), para que al recargar la página
  no se reenvíe el formulario. El resultado aparece en la alerta de la esquina superior derecha.
- Si un formulario tiene errores, el servlet vuelve a abrir el modal con los datos escritos y muestra el error.

Ejemplo, módulo Clientes:

| Acción | Método | Petición |
|---|---|---|
| Ver préstamos en mora | GET | `/clientes?tab=activos&filtro=mora` |
| Abrir el modal de edición | GET | `/clientes?accion=editar&id=2` |
| Registrar / actualizar | POST | `/clientes` con `accion=registrar` o `accion=actualizar` |
| Eliminar | POST | `/clientes` con `accion=eliminar` |
| Prestar | POST | `/clientes` con `accion=prestar` (cliente, libro, días) |
| Devolver | POST | `/clientes` con `accion=devolver` |

## Reglas del negocio (las mismas de la versión PHP)

- Solo el personal con sesión iniciada entra a los módulos (`FiltroSesion`).
- Las contraseñas se guardan cifradas con **BCrypt**, el mismo algoritmo de `password_hash()` de PHP:
  las cuentas creadas en la versión PHP también inician sesión aquí.
- Un cliente **en mora** no recibe nuevos préstamos. Máximo **3 préstamos activos** por cliente. Plazo de 1 a 30 días.
- El préstamo se registra en la **sucursal elegida en el menú** y con el usuario que inició sesión.
- Solo se prestan libros disponibles y con unidades. Prestar descuenta una unidad y devolver la suma, con
  **transacciones** (se guardan las dos operaciones o ninguna).
- La salida de unidades no puede dejar un libro en negativo.
- No se elimina un cliente, libro, proveedor o sucursal que tenga registros relacionados.
- Documentos, NIT y nombres de sucursal únicos. Correo y teléfono opcionales, pero si se escriben deben ser válidos.
- Todas las consultas usan `PreparedStatement` (evita inyección SQL) y las vistas escapan los datos con `c:out`
  y `fn:escapeXml` (evita inyección de código en la página).

## Arquitectura (MVC)

```
BiblioRedWeb/
├── pom.xml                                  Dependencias: Servlet 6, JSTL 3, MySQL Connector/J, jBCrypt, JUnit 5
├── src/main/java/com/bibliored/
│   ├── modelo/        Cliente, Libro, Proveedor, Sucursal, Usuario, Prestamo (JavaBeans)
│   ├── dao/           Conexion + ClienteDAO, LibroDAO, ProveedorDAO, SucursalDAO, UsuarioDAO,
│   │                  PrestamoDAO y EstadisticaDAO (acceso a datos con JDBC)
│   ├── controlador/   BaseServlet + un servlet por módulo (doGet / doPost)
│   └── util/          Validacion, Seguridad (BCrypt), Resultado, FiltroSesion, FiltroCodificacion
├── src/main/resources/db.properties         Datos de conexión a MySQL
├── src/main/webapp/
│   ├── index.jsp                            Redirige al inicio
│   ├── Assets/                              css, iconos e img de la versión PHP; js/funciones.js
│   ├── WEB-INF/web.xml                      Filtros, codificación UTF-8 y página de error 404
│   └── WEB-INF/vistas/
│       ├── plantilla/encabezado.jspf        Menú lateral (equivale a Templates/header.php)
│       ├── plantilla/pie.jsp                Alertas y scripts (equivale a Templates/footer.php)
│       └── login, inicio, clientes, inventario, sucursales, proveedores, consultas (index.jsp de cada módulo)
├── src/test/java/                           Pruebas unitarias (JUnit 5)
├── docs/capturas/                           Capturas de pantalla
└── PRUEBAS.md                               Casos de prueba ejecutados y resultados
```

Las vistas están dentro de `WEB-INF` para que no se puedan abrir directamente desde el navegador:
solo se llega a ellas a través de los servlets.

## Elementos JSP utilizados

| Elemento | Dónde |
|---|---|
| Directiva `page` (contentType, pageEncoding, import) | Todas las JSP; `import` en `pie.jsp` |
| Directiva `include` | Todas las vistas incluyen `plantilla/encabezado.jspf` |
| Directiva `taglib` (JSTL core, fmt y functions) | Todas las vistas |
| Acción `<jsp:include>` | `pie.jsp` en todas las vistas |
| Acciones `<jsp:useBean>` y `<jsp:getProperty>` | Modales de cliente, libro, proveedor y sucursal |
| Declaración `<%! %>` | Método `generadaEl()` en `pie.jsp` |
| Expresión `<%= %>` | Fecha y hora de generación en `pie.jsp` (comentario HTML) |
| Scriptlet `<% %>` | `index.jsp` |
| Lenguaje de expresiones (EL) `${...}` | Todas las vistas |
| JSTL core: `c:forEach`, `c:if`, `c:choose`, `c:when`, `c:otherwise`, `c:out`, `c:set`, `c:remove`, `c:url`, `c:param` | Todas las vistas |
| JSTL fmt: `fmt:formatDate`, `fmt:formatNumber`, `fmt:setLocale` | Fechas (dd/MM/yyyy) y cifras |
| JSTL functions: `fn:escapeXml` | Valores de los formularios |
| Comentarios JSP `<%-- --%>` | Todas las vistas |

## Requisitos

- JDK 17 o superior
- Apache Tomcat **10.1** (usa `jakarta.servlet`; Tomcat 9 o anteriores no sirven)
- MySQL o MariaDB (XAMPP) con la base de datos `bibliored` importada
- Maven (ya viene integrado en NetBeans, IntelliJ y la extensión Java de VS Code)

## Cómo ejecutarlo

1. Enciende MySQL en XAMPP y verifica que exista la base de datos `bibliored`.
2. Si tu usuario o contraseña de MySQL no son `root` y vacía, cámbialos en `src/main/resources/db.properties`.
3. Abre la carpeta `BiblioRedWeb` en NetBeans (Open Project) o IntelliJ; se reconoce como proyecto Maven.
4. Configura Tomcat 10.1 como servidor y ejecuta el proyecto (Run).
5. Abre `http://localhost:8080/BiblioRedWeb/` e inicia sesión con una cuenta de la tabla `personal`
   (con los datos de prueba: `admin@bibliored.com` / `admin123`).

Sin IDE: `mvn package` genera `target/BiblioRedWeb.war`; cópialo a la carpeta `webapps` de Tomcat.
Pruebas unitarias: `mvn test`.
