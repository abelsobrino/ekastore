# Eka Store — v1.0.2

Sistema de gestión administrativa para el emprendimiento de productos Natura y Yanbal.

## Funcionalidades

| Módulo | Operaciones |
| --- | --- |
| Autenticación | Inicio y cierre de sesión, protección de rutas y CSRF |
| Productos | Registro, edición, consulta y búsqueda |
| Inventario | Entradas, salidas y consulta de existencias e historial |
| Clientes | Registro, edición y búsqueda |
| Pedidos | Registro, seguimiento de estados y búsqueda |
| Pagos | Pagos parciales y completos, validación del saldo |
| Envíos nacionales | Registro, seguimiento y confirmación de recepción |
| Entregas locales | Programación y confirmación |
| Proveedores | Registro, edición y búsqueda |
| Reabastecimiento | Registro de compras a proveedores y entrada automática de stock |
| Ingresos y egresos | Consulta de pagos y compras, registro manual de otros movimientos |
| Reportes | Pedidos, ingresos, egresos, saldo y existencias actuales |
| Promociones | Registro, edición, descuento y vigencia |

Las promociones son informativas: no alteran automáticamente el precio de los pedidos.
Los ingresos por pagos y egresos por reabastecimientos se calculan a partir de sus registros originales: no deben registrarse nuevamente como movimientos manuales. El valor de los pedidos no equivale necesariamente al dinero cobrado. Las existencias del reporte corresponden al momento de consulta.

## Tecnologías y estructura

- Java 25, Spring Boot, Spring Data JPA y Spring Security.
- React, TypeScript, Vite y CSS.
- PostgreSQL (Supabase).
- Docker y Render.

```text
backend/        API REST, seguridad, entidades, repositorios y servicios
  src/test/     Pruebas automatizadas
frontend/       Interfaz web y servicios HTTP
database/       Migración SQL de la versión 1.0.2
docs/           Lista de verificación de la entrega
Dockerfile      Empaquetado para despliegue
```

## Actualizar una instalación existente

1. Conservar una copia del proyecto anterior y respaldar la base de datos.
2. Abrir el proyecto existente de Supabase y ejecutar el archivo **database/002_v1.0.2.sql** en SQL Editor. Es una migración aditiva: no elimina tablas ni registros anteriores. Requiere la estructura v1.0.1 (en particular public.producto). No es un instalador de una base vacía.
3. Mantener la conexión JDBC y las credenciales que ya funcionaban. La migración habilita RLS en las tablas nuevas; el usuario JDBC de servidor debe tener acceso autorizado (por ejemplo, el propietario de las tablas). Nunca compartir esas credenciales en GitHub ni en el frontend.

## Ejecutar en Windows (PowerShell)

Requisitos: JDK 25, Node.js compatible con el Vite del proyecto (se recomienda Node 24), conexión a PostgreSQL y acceso a las dependencias Maven/npm.

En la primera terminal, desde la carpeta del proyecto:

```powershell
cd backend
java -version
.\mvnw.cmd -v
$env:DB_URL = "jdbc:postgresql://HOST:PUERTO/postgres?sslmode=require"
$env:DB_USER = "USUARIO_EXISTENTE"
$env:DB_PASSWORD = "CONTRASEÑA_EXISTENTE"
$env:APP_USER = "USUARIO_ADMIN"
$env:APP_PASSWORD = "CONTRASEÑA_ADMIN"
.\mvnw.cmd spring-boot:run
```

Reemplazar los ejemplos por los valores que ya se utilizaban. No cerrar esa terminal. El backend escucha normalmente en el puerto 8080.

En una segunda terminal, desde la carpeta del proyecto:

```powershell
cd frontend
npm.cmd ci
npm.cmd run dev
```

Abrir http://localhost:5173 e iniciar sesión. Usar npm.cmd evita el bloqueo de scripts npm.ps1 de PowerShell. Si aparece ECONNREFUSED o falla el token de seguridad, verificar que el backend siga ejecutándose y que la conexión a PostgreSQL sea correcta.

## Pruebas

Desde backend:

```powershell
.\mvnw.cmd clean test
```

Se incluyen 18 pruebas unitarias con JUnit y Mockito. No necesitan una base de datos real. Cubren inventario, pedidos, pagos, envíos, entregas, proveedores, reabastecimiento, promociones y reportes. La prueba de arranque de Spring es optativa: con las variables de conexión configuradas y una base de pruebas migrada, ejecutar:

```powershell
$env:EKA_INTEGRATION_TEST = "true"
.\mvnw.cmd test
Remove-Item Env:EKA_INTEGRATION_TEST
```

Frontend:

```powershell
npm.cmd run build
npm.cmd run lint
```

Para las pruebas funcionales manuales, consultar docs/VERIFICACION.md. No presentar como aprobada una prueba que aún no se haya ejecutado.

## Despliegue

El Dockerfile compila frontend y backend para servirlos juntos. Configurar las mismas cinco variables privadas en el servicio de alojamiento y migrar la base antes de desplegar. No es necesario almacenar node_modules, dist o target en el repositorio.

## Cambios de esta versión

Incorpora los cinco módulos administrativos pendientes, amplía búsquedas, agrega validaciones de inventario, mejora mensajes de conflicto y añade pruebas automatizadas y documentación de instalación y verificación.

### Ajustes finales v1.0.2
Ejecutar también `database/003_orden_movimientos.sql` antes de iniciar el backend actualizado.
Los movimientos se ordenan por fecha descendente y, dentro del mismo día, por hora de registro descendente cuando se conoce. Los anteriores a esta migración no tienen hora histórica verificable.
Los egresos aparecen en rojo con signo negativo; los ingresos en negro. El menú y el contenido se desplazan independientemente.
