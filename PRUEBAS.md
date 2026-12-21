# Pruebas de FreshMarket

Hemos usado la guía de pruebas del profe como lista de comprobación. Aquí solo apuntamos lo que **hemos probado de verdad**.

## 1. Pruebas de la API (automáticas)

Probamos la API de PHP con una base de datos MySQL/MariaDB limpia (`freshmarket_db.sql` + `datos_prueba.sql`) lanzando peticiones reales y mirando la respuesta y lo que quedaba en la base de datos.

Resultado: **44 de 44 correctas (PASS)**. El código de la primera columna es el de la guía del profe.

| Caso de la guía | Qué se comprueba | Resultado |
|---|---|---|
| API-01/12/13 | GET productos, JSON UTF-8 | PASS |
| API-07/CAT-05 | Stock 0 no aparece | PASS |
| API-14 | Campos de producto | PASS |
| API-02 | Filtro categoría | PASS |
| API-03 | Categoría inexistente | PASS |
| API-04 | Búsqueda q=leche | PASS |
| API-05 | Búsqueda sin resultados | PASS |
| SEC | Inyección SQL en q sin efecto | PASS |
| API-20 | POST en productos -> 405 | PASS |
| CAL/INT | Ejemplo guía: base 9,69, IVA 0,97, total 10,66 (el servidor ignora el precio del cliente) | PASS |
| API-26/27/28/29 | Pedido válido 201 con ID, cabecera y 3 líneas | PASS |
| API-30/PED-29 | Stock descontado | PASS |
| HIS/API-48/49 | Total guardado = total con IVA | PASS |
| API-32 | Dos pedidos consecutivos, IDs distintos | PASS |
| API-33 | Sin cuerpo -> 400 | PASS |
| API-34 | JSON mal formado -> 400 | PASS |
| API-37 | Nombre vacío -> 400 | PASS |
| API-37b | Nombre solo espacios -> 400 | PASS |
| API-35 | Falta nombre -> 400 | PASS |
| API-38 | Líneas vacías -> 400 | PASS |
| API-39 | Falta producto_id -> 400 | PASS |
| API-40 | Producto inexistente -> 404 | PASS |
| API-41 | Cantidad 0 -> 400 | PASS |
| API-42 | Cantidad negativa -> 400 | PASS |
| API-43 | Cantidad decimal -> 400 | PASS |
| API-44 | Cantidad con texto -> 400 | PASS |
| API-45 | Cantidad > stock -> 409 | PASS |
| API-46 | Producto con stock 0 -> 409 | PASS |
| API-50 | Producto repetido: stock acumulado -> 409 | PASS |
| API-51/TRX-05 | Válido + sin stock: rechazo completo -> 409 | PASS |
| TRX-07 | ROLLBACK: stock original conservado | PASS |
| TRX-08 | Sin líneas huérfanas | PASS |
| API-52 | Nombre >100 caracteres -> 400 | PASS |
| API-52b | Dirección >200 caracteres -> 400 | PASS |
| API-25 | Tildes y ñ guardadas | PASS |
| API-31/PED-39 | Comprar todo el stock -> stock 0 | PASS |
| PED-40 | Producto sin stock deja de aparecer | PASS |
| CAL-07 | Producto de 0,01 €: total 0,01 | PASS |
| CAL-08 | Producto de 9999,99 €: total 10999,99 | PASS |
| API-20b | GET en crear_pedido -> 405 | PASS |
| API-54/58/59 | Historial con líneas y orden descendente | PASS |
| API-56 | Filtro por cliente | PASS |
| API-57 | Cliente inexistente: lista vacía | PASS |
| API-63 | Cliente con tildes | PASS |

No hemos probado todavía: dos pedidos a la vez por el último producto (API-53) y la caída de MySQL a mitad de transacción (TRX-02/03/04/06).

## 2. Compilación

`./gradlew assembleDebug` termina sin errores y genera el APK.

## 3. Prueba de aceptación en la app (para hacer a mano antes de entregar)

Los cambios de esta fase (IVA, límite de stock, migración de SQLite) están compilados pero **hay que ejecutarlos en el emulador** y marcar cada paso:

- [ ] Arrancar Apache y MySQL y abrir la app: carga el catálogo.
- [ ] Añadir 2 × Leche (1,15 €), 1 × Aguacate (2,89 €) y 3 × Pan integral (1,50 €).
- [ ] En el carrito: base imponible **9,69 €**, IVA **0,97 €**, total **10,66 €**.
- [ ] Cerrar la app del todo, volver a abrirla: el carrito sigue igual.
- [ ] Subir una cantidad con el + más allá del stock: sale el aviso y no deja.
- [ ] Confirmar el pedido con nombre y dirección: sale el mensaje con el ID y el total 10,66 €.
- [ ] El carrito queda vacío y el contador del menú a 0.
- [ ] Pedidos: aparece el pedido nuevo y al pulsarlo se ve el detalle.
- [ ] En phpMyAdmin hay filas en `pedidos` y `lineas_pedido` y el stock bajó.
- [ ] Con `datos_prueba.sql` importado: Galletas (stock 1) solo deja comprar 1 unidad y Refresco (stock 0) no aparece.
- [ ] Con Apache apagado: el catálogo muestra el error con Reintentar y el carrito sigue funcionando.
