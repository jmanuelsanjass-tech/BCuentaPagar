# Punto de Venta ERP

## Nota técnica del proyecto

Este repositorio contiene la base de un backend para la gestión de cuentas por pagar, con foco en operaciones de negocio relacionadas con clientes, productos, proveedores y ventas. La aplicación está implementada en Java con Spring Boot y usa PostgreSQL como motor de persistencia.

La lógica principal vive en la carpeta `demo/`, donde se encuentra el proyecto ejecutable. La colección de Postman en `postman/collections/` sirve como referencia para probar los endpoints de la API.

## Objetivo del sistema

El backend permite:

- Registrar y consultar clientes.
- Gestionar productos y su inventario.
- Administrar proveedores.
- Registrar ventas con detalle de productos.
- Autenticar usuarios mediante sesión HTTP con Spring Security.
- Monitorear la salud del servicio a través de Spring Actuator.

## Stack tecnológico

- Java 25 (LTS)
- Spring Boot 4.2.0-SNAPSHOT
- Spring Web
- Spring Data JPA
- Spring Security
- PostgreSQL 15
- Maven
- Docker / Docker Compose
- Postman para pruebas manuales

## Estructura del repositorio

- `demo/`: proyecto principal de Spring Boot.
- `demo/src/main/java/com/ejemplo/proveedor`: paquetes de dominio, servicios, controladores y repositorios.
- `demo/src/main/resources`: configuración de entorno (`application-dev.properties`, `application-prod.properties`, `application-test.properties`).
- `demo/docker-compose.yaml`: infraestructura local con PostgreSQL y backend.
- `postman/collections/Cuentas-por-Pagar.postman_collection.json`: colección de pruebas de la API.

## Arquitectura

La solución sigue una arquitectura por capas:

- `controller`: expone endpoints REST.
- `service`: encapsula la lógica de negocio.
- `repository`: persistencia con Spring Data JPA.
- `model`: entidades del dominio.
- `dto`: objetos de entrada y salida.
- `config`: configuración de seguridad, CORS y autenticación.

### Entidades principales

- `Cliente`: información del cliente, dirección, estado y auditoría.
- `Producto`: código de barras, nombre, costo y relación con inventario.
- `Proveedor`: dato de proveedor para compras y relación comercial.
- `Venta`: cabecera de la venta con total, fecha y estado.
- `VentaDetalle`: líneas o conceptos incluidos en la venta.
- `Usuario` y `Rol`: modelo de seguridad y autorización.

## Seguridad

La API utiliza Spring Security con autenticación basada en sesión. Los usuarios se registran y validan mediante endpoints bajo `/api/auth`.

Configuración relevante:

- CSRF deshabilitado.
- CORS habilitado para `https://zapateria-erp-front.web.app` y `http://localhost:4200`,
  con credenciales para la autenticación basada en sesión.
- En producción, la cookie de sesión usa `SameSite=None; Secure` para que el navegador
  pueda enviarla entre el frontend y la API. El cliente debe enviar solicitudes con
  credenciales habilitadas.
- Endpoints públicos:
  - `/`
  - `/actuator/health`
  - `/api/auth/**`
- El resto de endpoints requiere autenticación.

El usuario inicial se crea con el rol `ADMIN` al arrancar la aplicación si existen las variables `APP_SECURITY_USERNAME` y `APP_SECURITY_PASSWORD` en el archivo `.env` de `demo/`. Si ese usuario ya existe, se conserva su contraseña cuando coincide con la variable y se le agrega el rol `ADMIN` si aún no lo tiene.

### CRUD de usuarios y roles

Las rutas `/api/usuarios/**` y `/api/roles/**` requieren el rol `ADMIN`.

Usuarios:

- `GET /api/usuarios` y `GET /api/usuarios/{id}`
- `POST /api/usuarios` para crear; acepta `username`, `password`, `activo` y `roles` (IDs de rol).
- `PUT /api/usuarios/{id}` para actualizar; acepta `username`, `password` opcional, `activo` y `roles` opcional.
- `DELETE /api/usuarios/{id}`

Roles:

- `GET /api/roles` y `GET /api/roles/{id}`
- `POST /api/roles` y `PUT /api/roles/{id}`; aceptan `nombre` y `descripcion`.
- `DELETE /api/roles/{id}`; devuelve conflicto si el rol está asignado a usuarios.

Las respuestas de usuario no incluyen la contraseña. Las contraseñas recibidas por el CRUD se almacenan cifradas con BCrypt.

Si la base de datos ya existía con las columnas `usuarios.enabled` y `roles.id`, ejecuta una vez `demo/src/main/resources/db/manual/migrate_usuarios_roles.sql` sobre la base `Tienda` antes de iniciar la nueva versión. Esta migración conserva los IDs y la relación `usuarios_roles`.

### CRUD de órdenes de compra

Las rutas `/api/ordenes-compra/**` requieren el rol `ADMIN` o `INVENTARIOS`.

- `GET /api/ordenes-compra` y `GET /api/ordenes-compra/{id}` para consultar.
- `POST /api/ordenes-compra` para crear.
- `PUT /api/ordenes-compra/{id}` para actualizar.
- `DELETE /api/ordenes-compra/{id}` para eliminar.

El cuerpo de creación y actualización acepta `empresaId`, `numeroOc`, `proveedorId`, `fechaOrden`, `estado`, `moneda`, `montoTotal`, `solicitadoPor`, `aprobadoPor` y `aprobadoEn`. `estado` puede ser `BORRADOR`, `APROBADA`, `CERRADA` o `CANCELADA`; si se omite, usa `BORRADOR`. `montoTotal` puede omitirse y usa `0`. El número de orden debe ser único por empresa y quien solicita no puede ser quien aprueba. `idOrdenCompra` se genera con `uuidv7()` y `creadoEn` con el valor por defecto de la base de datos.

Las líneas se administran dentro de la orden:

- `GET /api/ordenes-compra/{ordenCompraId}/lineas` y `GET /api/ordenes-compra/{ordenCompraId}/lineas/{id}`.
- `POST /api/ordenes-compra/{ordenCompraId}/lineas`, `PUT /api/ordenes-compra/{ordenCompraId}/lineas/{id}` y `DELETE /api/ordenes-compra/{ordenCompraId}/lineas/{id}`.

El cuerpo de línea acepta `numeroLinea`, `descripcion`, `cantidadOrdenada`, `precioUnitario`, `cantidadRecibida` y `cuentaContableId`. La cantidad ordenada debe ser mayor que cero; los importes y cantidades no pueden ser negativos. El número de línea debe ser único dentro de la orden. `cantidadRecibida` se inicializa en cero si se omite. Al crear, actualizar o eliminar una línea, el servicio recalcula `montoTotal` como la suma de cantidad ordenada por precio unitario. Las operaciones de línea también verifican que existan la orden y la cuenta contable referenciadas.

### Compras e items de compra

Las rutas `/api/compras/**` y `/api/detalle-compras/**` requieren `ADMIN`, `COMPRAS` o `INVENTARIOS`.

- Compras: `GET /api/compras`, `GET /api/compras/{id}`, `POST /api/compras`, `PUT /api/compras/{id}` y `DELETE /api/compras/{id}`.
- Detalles: `GET /api/detalle-compras`, `GET /api/detalle-compras/{id}`, `POST /api/detalle-compras`, `PUT /api/detalle-compras/{id}` y `DELETE /api/detalle-compras/{id}`.
- Consultar detalles de una compra: `GET /api/compras/{id}/detalles`.

El request de compra recibe `folioCompra`, `idProveedor`, `fechaCompra`, `iva`, `metodoPago`, `estatus` y `observaciones`. La fecha usa el día actual si se omite; IVA inicia en cero, método en `CREDITO` y estatus en `PENDIENTE`. Folio único; métodos permitidos: `CONTADO`, `CREDITO`, `TRANSFERENCIA` y `TARJETA`; estatus: `PENDIENTE`, `RECIBIDA`, `CANCELADA` y `PAGADA`. Subtotal y total son calculados por el servicio, no se reciben en el request.

El request de detalle recibe `idCompra`, `idProducto`, `cantidad` y `costoUnitario`. Cantidad y costo deben ser mayores que cero. El subtotal de línea se calcula como cantidad por costo unitario; al crear, actualizar o borrar una línea se recalculan el subtotal de la compra y su total (subtotal más IVA). El borrado de una compra elimina sus detalles mediante la llave foránea en cascada. El usuario y fecha de auditoría se generan en el backend.

### Recepciones, facturas de proveedor, pagos y políticas

Permisos:

- `/api/recepciones-mercancia/**`: `ADMIN` o `INVENTARIOS`.
- `/api/facturas-proveedor/**` y `/api/pagos/**`: `ADMIN` o `CONTABILIDAD`.
- `/api/politicas-aprobacion/**` y `/api/bitacora-auditoria/**`: `ADMIN`.

Los cuatro recursos admiten `GET` colección, `GET /{id}`, `POST`, `PUT /{id}` y `DELETE /{id}`. Las líneas de factura se administran bajo `/api/facturas-proveedor/{facturaId}/lineas` con las mismas operaciones CRUD.

Recepciones: `/api/recepciones-mercancia`. El cuerpo requiere `empresaId`, `numeroRecepcion`, `ordenCompraId`, `fechaRecepcion` y `recibidoPor`. El número es único por empresa y la orden debe pertenecer a la misma empresa.

Facturas: `/api/facturas-proveedor`. El cuerpo acepta `empresaId`, `numeroFactura`, `proveedorId`, `fechaFactura`, `fechaVencimiento`, `moneda`, `ordenCompraId`, `recepcionId`, `montoNeto`, `montoImpuestos`, `montoTotal`, `estado`, `estadoConciliacion`, `aprobadoPagoPor`, `aprobadoPagoEn` y `creadoPor`. El total debe ser neto más impuestos, el vencimiento no puede preceder a la fecha factura, y la unicidad se aplica por empresa, proveedor y número. El saldo pendiente es calculado por PostgreSQL. No se elimina una factura vinculada a pagos.

Líneas de factura: el cuerpo acepta `numeroLinea`, `ordenCompraLineaId`, `descripcion`, `cantidad`, `precioUnitario`, `montoNeto`, `montoImpuestos` y `cuentaContableId`. Crear, modificar o eliminar líneas recalcula neto, impuestos y total de la factura; una línea de orden, cuando se especifica, debe pertenecer a la orden asociada a la factura.

Pagos: `/api/pagos`. El cuerpo acepta `empresaId`, `numeroPago`, `proveedorId`, `facturaId`, `fechaPago`, `monto`, `moneda`, `metodoPago`, `referencia`, `estado`, `aprobadoPor` y `ejecutadoPor`. El aprobador y ejecutor deben ser distintos. Los pagos `CONFIRMADO` recalculan el monto pagado y el estado de la factura vinculada; no pueden exceder el total. La factura debe coincidir con empresa, proveedor y moneda.

### Bancos

Las rutas `/api/bancos/**` requieren `ADMIN`, `TESORERIA` o `CONTABILIDAD`.

- `GET /api/bancos` y `GET /api/bancos/{id}` para consultar.
- `POST /api/bancos` para crear; `PUT /api/bancos/{id}` para actualizar.
- `DELETE /api/bancos/{id}` para eliminar.

El cuerpo acepta `codigoBanco`, `nombre`, `nombreCorto`, `codigoSwiftBic`, `pais` y `activo`. El código es único; país usa dos letras ISO y por defecto es `MX`; SWIFT/BIC, si se proporciona, debe tener 8 u 11 caracteres alfanuméricos. `activo` es verdadero por defecto. Los timestamps se generan/actualizan en el backend. Antes del despliegue, crea la tabla con `demo/src/main/resources/db/manual/create_bancos.sql`.

Políticas: `/api/politicas-aprobacion`. El cuerpo acepta `empresaId`, `tipoTransaccion` (`FACTURA` o `PAGO`), `montoMinimo`, `montoMaximo`, `rolRequerido`, `ordenSecuencia` y `activo`. El rango máximo, si existe, no puede ser menor que el mínimo.

Bitácora: `/api/bitacora-auditoria` expone CRUD completo según lo solicitado. El cuerpo acepta `tabla`, `operacion` (`INSERT`, `UPDATE` o `DELETE`), `registroId`, `datosAnteriores` y `datosNuevos` (objetos JSON o `null`). El ID, marca temporal, usuario de base de datos y transacción se generan en PostgreSQL.

## Base de datos

El proyecto está configurado para usar PostgreSQL con la siguiente base por defecto:

- Base de datos: `Tienda`
- Usuario: `postgres`
- Puerto: `5432`

La configuración se define en `demo/src/main/resources/application-dev.properties` y se sobrescribe con variables de entorno en Docker.

## Ejecución con Docker

1. Desde la raíz del repositorio, crea el archivo de entorno:

   ```bash
   copy demo\.env.example demo\.env
   ```

2. Ajusta los valores de `demo/.env`:

   ```env
   DB_PASSWORD=tu_password_seguro_db
   APP_SECURITY_USERNAME=admin
   APP_SECURITY_PASSWORD=tu_password_seguro
   ```

3. Levanta los servicios:

   ```bash
   docker compose -f demo/docker-compose.yaml up --build
   ```

Esto iniciará la base de datos PostgreSQL y la API backend en el puerto `8080`.

## Ejecución local sin Docker

Desde la carpeta `demo/`:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

En Windows PowerShell:

```powershell
./mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev
```

Asegúrate de definir las variables de entorno necesarias antes de iniciar la aplicación.

## Endpoints principales

### Autenticación

- `POST /api/auth/login`
- `POST /api/auth/register`
- `POST /api/auth/logout`

### Clientes

- `GET /api/clientes`
- `GET /api/clientes/{id}`
- `POST /api/clientes`
- `PUT /api/clientes/{id}`
- `DELETE /api/clientes/{id}`

El request admite `limiteCredito` con precisión de hasta 16 dígitos enteros y 2 decimales; debe ser mayor o igual a cero. Si se omite, se guarda `0.00`. Las respuestas CRUD incluyen el valor. En bases existentes, aplica `demo/src/main/resources/db/manual/alter_clientes_limite_credito.sql` antes del despliegue.

### Productos

- `GET /api/productos`
- `GET /api/productos/buscar?nombre={valor}`
- `GET /api/productos/buscar/predictivo?nombre={valor}` (también acepta `termino`; coincidencias por nombre o código de barras; mínimo 2 caracteres)
- `GET /api/productos/id/{id}`
- `GET /api/productos/{codigoBarras}`
- `POST /api/productos`
- `PUT /api/productos/id/{id}`
- `PUT /api/productos/{codigoBarras}`
- `DELETE /api/productos/id/{id}`
- `DELETE /api/productos/{codigoBarras}`

Los productos se persisten en `public.inventarios`. El request acepta `codigoProducto`, `codigoBarras`, `nombre`, `descripcion`, `marca`, `precio`, `stock`, `unidadMedida`, `idProveedor`, `estado`, `activo`, `usuarioAuditoria` y `qrCode`. Los dos códigos son únicos; si no se envía `codigoProducto`, se toma `codigoBarras`. `stock` usa `0`, unidad `PIEZA`, estado `activo` y `activo` verdadero por defecto. El precio debe ser mayor que cero y el stock no puede ser negativo. `categoria` ya no pertenece al esquema actualizado.

### Alertas de stock

El backend publica alertas en tiempo real con PostgreSQL `pg_notify`, Spring WebSocket STOMP y el tópico `/topic/stock-alerts`.

- Ejecuta una vez `demo/src/main/resources/db/manual/create_stock_alert_trigger.sql` sobre PostgreSQL antes de iniciar el listener.
- El trigger `trg_inventarios_stock_alert` se dispara después de insertar o actualizar `stock` o `stock_min` en `public.inventarios`.
- Inserta una alerta cuando el producto nuevo cumple el mínimo. En actualizaciones evita repetir una alerta si el stock continúa bajo y vuelve a notificar al cruzar el mínimo, cambiar `stock_min` o alcanzar stock cero.
- El listener `StockAlertListener` ejecuta `LISTEN stock_alert`, reintenta la conexión a PostgreSQL cada 3 segundos si se pierde y publica el payload recibido mediante `StockAlertPushService`.
- El mensaje incluye `severity`, `id_producto`, `codigo_producto`, `nombre`, `stock_actual`, `stock_min`, `id_proveedor` y `mensaje`. La severidad es `critical` a cero o menos y `warning` entre el mínimo y uno positivo.

El endpoint WebSocket se configura en `/ws-native`. Los usuarios con `ADMIN` o `INVENTARIOS` pueden recibir el tópico desde el frontend. CORS y credenciales deben permitir el origen del frontend; la aplicación debe iniciarse con una conexión válida a PostgreSQL para activar el listener.

### Catálogos de inventario

Los CRUD de las tablas de inventario se exponen bajo estos recursos (requieren rol `ADMIN` o `INVENTARIOS`):

| Tabla | Recurso |
| --- | --- |
| `"Universo"` | `/api/universo` |
| `inventarios` | `/api/inventarios` |
| `producto_variante` | `/api/producto-variantes` |
| `almacenes` | `/api/almacenes` |
| `proveedor_almacen` | `/api/proveedor-almacen` |
| `inventario_almacen` | `/api/inventario-almacen` |
| `atributos_producto` | `/api/atributos-producto` |
| `atributo_valor` | `/api/atributo-valores` |
| `producto_variante_atributo` | `/api/producto-variante-atributos` |

Cada recurso tiene `GET` para listar y consultar por ID, `POST` para crear, `PUT /{id}` para actualizar y `DELETE /{id}` para eliminar. En la tabla de unión, la clave compuesta se consulta, actualiza y elimina con `/{idVariante}/{idValor}`; para crear se envían ambos campos en el JSON. Las referencias a producto, proveedor, almacén, variante y atributo deben existir.

El recurso `/api/proveedor-almacen` admite filtros opcionales `idProveedor` e `idAlmacen`. El request acepta ambos IDs, `proveedorPreferente`, `plazoEntregaDias`, `observaciones` y `activo`; la pareja proveedor-almacén debe ser única. `proveedorPreferente` inicia en `false`, `activo` en `true` y `plazoEntregaDias`, cuando se envía, no puede ser negativo.

El recurso `/api/universo` ofrece CRUD por ID. Además, `PUT /api/universo/actualizar-por-numeros` recibe `R1` a `R6`, `FECHA` en formato `dd/MM/yyyy` y `BOLSE`; busca la fila donde `numero_1` a `numero_6` coincidan respectivamente con `R1` a `R6`, y actualiza `indicador=true`, `fecha=FECHA` y `cantidad=BOLSE`. Por ejemplo: `{"R1":1,"R2":2,"R3":3,"R4":4,"R5":5,"R6":6,"FECHA":"09/12/2026","BOLSE":7}`. Devuelve `404` si no existe esa fila. En producción, crea la tabla ejecutando `demo/src/main/resources/db/manual/create_universo.sql`; para una base existente con `fecha` como texto `dd/MM/yyyy`, ejecuta `demo/src/main/resources/db/manual/alter_universo_fecha_to_date.sql`.

El recurso `/api/inventarios` ofrece el CRUD directo de la misma tabla, con los campos y validaciones del esquema actualizado. Aplica la migración correspondiente antes de desplegar sobre una base que tenga la definición anterior.

### Proveedores

- `GET /api/proveedores`
- `GET /api/proveedores/{id}`
- `POST /api/proveedores`
- `PUT /api/proveedores/{id}`
- `DELETE /api/proveedores/{id}`

### Ventas

- `GET /api/ventas`
- `GET /api/ventas/{id}`
- `POST /api/ventas`
- `PUT /api/ventas/{id}`
- `DELETE /api/ventas/{id}`

En las operaciones de creación y actualización, el subtotal se calcula a partir de los detalles; el descuento es opcional (por defecto `0`) y el IVA es obligatorio. El total se calcula como `subtotal - descuento + iva`. La venta requiere un cliente existente. `tipoMoneda` admite `Pesos` (efectivo) y `Tarjeta de Crédito`; en efectivo, `montoRecibido` debe cubrir el total y el servidor calcula `montoSobrante` como el cambio. Con tarjeta, el servidor fija el monto recibido al total y el sobrante en cero. `bancoCorto` es opcional y guarda el nombre corto del banco (máximo 30 caracteres). Antes del despliegue, aplica `demo/src/main/resources/db/manual/alter_ventas_pago.sql` en PostgreSQL; el script también agrega `banco_corto`.

### Cuentas por cobrar

- `GET /api/cuentas-por-cobrar`
- `GET /api/cuentas-por-cobrar/{id}`
- `POST /api/cuentas-por-cobrar`
- `PUT /api/cuentas-por-cobrar/{id}`
- `DELETE /api/cuentas-por-cobrar/{id}`

Cada cuenta requiere un cliente y una venta existentes; la venta debe pertenecer al cliente indicado. Importe, saldo, días vencidos y límite de crédito toman `0` por defecto. Los estatus admitidos son `Pendiente`, `Pagado` y `Cancelado`.

### Historial de cuentas por cobrar

- `GET /api/cuentas-por-cobrar-historia`
- `GET /api/cuentas-por-cobrar-historia/{id}`
- `POST /api/cuentas-por-cobrar-historia`
- `PUT /api/cuentas-por-cobrar-historia/{id}`
- `DELETE /api/cuentas-por-cobrar-historia/{id}`

El alta requiere `idHistoria`, ya que la tabla no define una secuencia ni un valor predeterminado para esa clave. Cada movimiento debe referenciar una cuenta por cobrar existente. Los tipos admitidos son `ALTA`, `ABONO`, `Cancelado`, `PAGO_TOTAL`, `REESTRUCTURA`, `PRORROGA`, `CANCELACION`, `CASTIGO`, `BLOQUEO_CREDITO` y `DESBLOQUEO_CREDITO`. La eliminación de una cuenta con movimientos históricos está restringida por la llave foránea.

### Salud del sistema

- `GET /`
- `GET /actuator/health`

## Colección de Postman

La colección oficial de pruebas de la API se encuentra en:

- `postman/collections/Cuentas-por-Pagar.postman_collection.json`

Incluye ejemplos para autenticación, clientes, productos, proveedores, ventas y cuentas por cobrar con su historial.

## Observaciones técnicas relevantes

- El backend está preparado para trabajar con datos reales en PostgreSQL y con perfiles de entorno (`dev`, `prod`, `test`).
- El usuario base se inicializa automáticamente al arrancar la aplicación para facilitar la autenticación en entornos locales.
- El proyecto no incluye frontend ni UI; está pensado como API backend y expone servicios REST para consumo desde una aplicación cliente.
- La solución es extensible y modular, por lo que puede ampliarse con más módulos financieros, reportes, facturación y validaciones avanzadas.

## Conclusión

Este proyecto constituye una base sólida para un sistema de cuentas por pagar con gestión operativa de ventas y clientes, diseñado con buenas prácticas de Spring Boot, persistencia JPA y seguridad basada en sesión. Su estructura permite escalar a funcionalidades más complejas sin romper la organización del código.
