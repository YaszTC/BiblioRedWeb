# Pruebas de BiblioRed Web

Entorno de prueba: Apache Tomcat 10.1, Java 21, MariaDB 10.11.
Base de datos: `bibliored.sql` y `datos_prueba.sql` del proyecto (4 sucursales, 2 usuarios, 12 libros,
4 clientes, 9 préstamos: 6 activos y 2 en mora). Fecha de ejecución: 9 de diciembre de 2026.
Las capturas de pantalla están en `docs/capturas/`.

## 1. Pruebas unitarias (JUnit 5)

| # | Clase | Caso | Resultado |
|---|---|---|---|
| U1 | ValidacionTest | Cliente con todos los datos válidos no tiene errores | Aprobada |
| U2 | ValidacionTest | Cliente solo necesita documento y nombre; vacío tiene 2 errores | Aprobada |
| U3 | ValidacionTest | Documento con espacios o símbolos no es válido | Aprobada |
| U4 | ValidacionTest | Correo escrito sin dominio: "El correo no es válido" | Aprobada |
| U5 | ValidacionTest | Teléfono con letras no es válido | Aprobada |
| U6 | ValidacionTest | Proveedor solo necesita nombre y NIT | Aprobada |
| U7 | ValidacionTest | Sucursal necesita nombre, responsable y dirección | Aprobada |
| U8 | ValidacionTest | Libro con unidades negativas y sin proveedor | Aprobada |
| U9 | ValidacionTest | Libro con estado físico que no existe | Aprobada |
| U10 | ValidacionTest | Registro con contraseña corta o que no coincide | Aprobada |
| U11 | SeguridadTest | Verifica una contraseña cifrada por `password_hash` de PHP (`$2y$`) | Aprobada |
| U12 | SeguridadTest | Cifra y verifica una contraseña nueva | Aprobada |
| U13 | SeguridadTest | Un hash inválido no permite ingresar | Aprobada |

Resultado: **13 de 13 aprobadas**.

## 2. Pruebas funcionales (peticiones GET y POST sobre el servidor)

### Ingreso, sesión y menú

| # | Método | Caso | Resultado esperado | Resultado |
|---|---|---|---|---|
| L1 | GET | Abrir `/clientes` sin sesión | Redirige al login | Aprobada |
| L2 | POST | Contraseña incorrecta | "Correo o contraseña incorrectos" | Aprobada |
| L3 | POST | Correo con formato inválido | "Correo inválido" | Aprobada |
| L4 | POST | Ingresar con la cuenta de los datos de prueba (contraseña cifrada en PHP) | Entra al inicio | Aprobada |
| L5 | GET | Abrir `/login` con sesión iniciada | Redirige al inicio | Aprobada |
| I1 | GET | Inicio | Saludo, 5 tarjetas (12, 47, 4, 6, 2) y préstamos en mora | Aprobada |
| M1 | POST | Cambiar la sucursal del menú | Vuelve a la misma página | Aprobada |
| M2 | GET | Página siguiente | La sucursal elegida queda seleccionada y aparece la alerta | Aprobada |
| M3 | POST | Sucursal que no existe y dirección de regreso externa | No cambia y vuelve al inicio de la aplicación | Aprobada |
| O3 | GET | Abrir `/salir` con GET | No cierra la sesión | Aprobada |
| O4 | POST | Cerrar sesión | Vuelve al login y los módulos ya no abren | Aprobada |

### Clientes, préstamos y devoluciones

| # | Método | Caso | Resultado esperado | Resultado |
|---|---|---|---|---|
| C1 | GET | Clientes registrados | Lista con estado al día / en mora | Aprobada |
| C2 | POST | Registrar sin documento | Modal abierto y "El documento es obligatorio" | Aprobada |
| C3 | POST | Documento repetido | "Ya existe un cliente con ese documento" | Aprobada |
| C4 | POST | Correo inválido | Modal abierto con lo escrito y "El correo no es válido" | Aprobada |
| C5 | POST | Registrar solo con documento y nombre | "Cliente registrado" | Aprobada |
| C6 | GET | Editar | Modal abierto con los datos y acción actualizar | Aprobada |
| C7 | POST | Actualizar con tildes y correo en mayúsculas | Guardado; correo en minúsculas | Aprobada |
| C8 | GET | Detallar | Modal con datos y préstamos del cliente | Aprobada |
| C9 | POST | Eliminar un cliente con préstamos | Rechazado | Aprobada |
| C10 | POST | Eliminar un cliente sin préstamos | "Cliente eliminado" | Aprobada |
| C11 | POST | Nombre con código `<script>` | Se muestra como texto, no se ejecuta | Aprobada |
| P1 | POST | Prestar a un cliente en mora | Rechazado | Aprobada |
| P2 | POST | Prestar un libro agotado | "Este libro no tiene unidades disponibles" | Aprobada |
| P3 | POST | Prestar un libro no disponible | Rechazado | Aprobada |
| P4 | POST | Plazo de 31 días | "El plazo debe estar entre 1 y 30 días" | Aprobada |
| P5 | POST | Sin libro | "Selecciona el cliente y el libro" | Aprobada |
| P6 | POST | Préstamo válido de 10 días | "Préstamo registrado. Debe devolverse en 10 días." | Aprobada |
| P7 | - | Revisión en la base de datos | Unidad descontada y préstamo en la sucursal del menú | Aprobada |
| P8 | POST | Cuarto préstamo activo | "El cliente ya tiene 3 préstamos activos" | Aprobada |
| P9 | GET | Filtro "Solo en mora" y "Solo al día" | Cantidades iguales a las de la base de datos | Aprobada |
| P10 | POST | Devolver un préstamo vencido | "Devolución registrada con 10 días de retraso"; la unidad vuelve | Aprobada |
| P11 | POST | Devolver el mismo préstamo otra vez | "El préstamo no existe o ya fue devuelto" | Aprobada |
| P12 | GET | Historial | Entregas "A tiempo" y "Con retraso" | Aprobada |

### Inventario

| # | Método | Caso | Resultado esperado | Resultado |
|---|---|---|---|---|
| V1 | GET | Pestaña stock bajo por `?tab=stock` | Abre esa pestaña | Aprobada |
| V2 | POST | Registrar sin título | Modal abierto y "El título es obligatorio" | Aprobada |
| V3 | POST | Título y autor que ya existen | "Ese libro ya está registrado" | Aprobada |
| V4 | POST | Registrar sin categoría, dañado y no disponible | "Libro registrado" | Aprobada |
| V5 | GET | Pestaña no disponibles | Aparece el libro nuevo | Aprobada |
| V6 | POST | Salida mayor a las unidades | "Solo hay 3 unidades disponibles" | Aprobada |
| V7 | POST | Entrada de 5 y salida de 2 | Unidades: 3 + 5 - 2 = 6 | Aprobada |
| V8 | POST | Cantidad 0 | "Indica una cantidad mayor a cero" | Aprobada |
| V9 | GET | Editar | Modal con datos y estado físico seleccionado | Aprobada |
| V10 | POST | Eliminar un libro con préstamos | Rechazado | Aprobada |
| V11 | POST | Eliminar un libro sin préstamos | "Libro eliminado" | Aprobada |

### Proveedores

| # | Método | Caso | Resultado esperado | Resultado |
|---|---|---|---|---|
| R1 | POST | Registrar sin nombre | "El nombre es obligatorio" | Aprobada |
| R2 | POST | NIT repetido | "Ya existe un proveedor con ese NIT" | Aprobada |
| R3 | POST | Registrar solo con nombre y NIT | "Proveedor registrado" | Aprobada |
| R4 | POST | Actualizar | Datos guardados | Aprobada |
| R5 | GET | Libros por proveedor (`?tab=libros&proveedor=1`) | Libros del proveedor | Aprobada |
| R6 | POST | Eliminar un proveedor con libros | Rechazado | Aprobada |
| R7 | POST | Eliminar un proveedor sin libros | "Proveedor eliminado" | Aprobada |

### Sucursales

| # | Método | Caso | Resultado esperado | Resultado |
|---|---|---|---|---|
| S1 | POST | Registrar sin nombre | "El nombre es obligatorio" | Aprobada |
| S2 | POST | Nombre repetido | "Ya existe una sucursal con ese nombre" | Aprobada |
| S3 | POST | Registrar | "Sucursal registrada" | Aprobada |
| S4 | POST | Actualizar | Datos guardados | Aprobada |
| S5 | GET | Personal por sucursal | Personal de la sucursal elegida | Aprobada |
| S6 | GET | Préstamos por sucursal | Préstamos de la sucursal elegida | Aprobada |
| S7 | POST | Eliminar una sucursal con personal o préstamos | Rechazado | Aprobada |
| S8 | POST | Eliminar una sucursal sin registros | "Sucursal eliminada" | Aprobada |

### Consultas y otros

| # | Método | Caso | Resultado esperado | Resultado |
|---|---|---|---|---|
| Q1 | GET | Filtrar libros por categoría "Terror" | Solo los libros de esa categoría | Aprobada |
| Q2 | GET | Detallar un libro | Modal con datos y préstamos del libro | Aprobada |
| Q3 | GET | Pestaña préstamos en mora | Abre esa pestaña | Aprobada |
| Q4 | GET | Pestaña que no existe | Abre consulta de libros | Aprobada |
| O1 | POST | Acción que no existe | Respuesta 400 | Aprobada |
| O2 | GET | Dirección que no existe | Página "La página que buscas no existe" (404) | Aprobada |
| G1 | POST | Crear cuenta con datos inválidos | Formulario de registro con el error | Aprobada |
| G2 | POST | Crear cuenta con un correo que ya existe | "Ya existe una cuenta con esa identificación o correo" | Aprobada |
| G3 | POST | Crear cuenta válida | "Cuenta creada"; rol Bibliotecario; contraseña cifrada | Aprobada |
| G4 | POST | Ingresar con la cuenta nueva | Entra con su sucursal seleccionada en el menú | Aprobada |

Resultado: **70 de 70 aprobadas**.
