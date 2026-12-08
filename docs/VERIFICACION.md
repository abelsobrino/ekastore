# Verificación de Eka Store v1.0.2

Realizar en una base de pruebas o con registros ficticios; no modificar datos reales del negocio para una demostración.

| Caso | Acción | Resultado esperado |
| --- | --- | --- |
| P01 | Ejecutar las pruebas unitarias | 18 pruebas unitarias sin fallos; prueba de contexto omitida salvo activación explícita |
| P02 | Registrar proveedor y editar su teléfono | Datos persistidos y consultables |
| P03 | Comprar 5 unidades a S/ 10 de un producto existente | Stock sube 5 y aparece un egreso de S/ 50 una sola vez |
| P04 | Intentar compra con cantidad cero | Registro rechazado; stock sin cambios |
| P05 | Registrar un pago de pedido por S/ 30 | Aparece un ingreso de S/ 30 en cuentas |
| P06 | Registrar egreso manual de S/ 5 | Aparece como movimiento manual |
| P07 | Consultar reportes para las fechas anteriores | Se muestran ingresos, egresos y saldo correctos; considerar otros registros existentes |
| P08 | Registrar promoción de 10%, editar vigencia y deshabilitar | Cambia su estado; precio de pedidos no cambia automáticamente |
| P09 | Buscar producto, cliente y pedido existentes y un texto inexistente | Resultados filtrados sin alterar datos |
| P10 | Cerrar sesión y consultar una URL de API protegida | Acceso no autorizado |
| P11 | Recargar la página y reingresar | Los registros permanecen en PostgreSQL |
| P12 | Revisar los siete módulos anteriores | Sin regresiones en operaciones habituales |

Guardar capturas de la consola y las pantallas. Anotar resultados observados, fecha y cualquier incidencia.

## Verificación previa a la entrega del ZIP

- Dependencias del frontend instaladas mediante npm ci.
- Compilación TypeScript y Vite completada correctamente.
- Oxlint ejecutado: sin errores; advertencias de React no bloqueantes.
- Backend: no ejecutado en el entorno de preparación, que dispone de Java 21 y no resuelve el repositorio Maven. Se debe ejecutar con Java 25 en el equipo de desarrollo.
- Migración SQL y pruebas funcionales: pendientes de ejecución en el entorno autorizado de Supabase.
