# FreshMarket

App Android (Java) para comprar en un supermercado, con API en PHP + MySQL.
Práctica de 2.º DAM (C.E. Monlau) de **Iván Rosal Alcaraz** y **Nil Borràs**.

Qué lleva: catálogo con RecyclerView, navegación con Fragments (menú de abajo), carrito guardado en SQLite,
favoritos, conexión con la API usando Retrofit/JSON y pedidos que se guardan en MySQL.

---

## Para ejecutarlo (paso a paso)

### Lo que hay que tener instalado

| Programa | Para qué | Dónde |
|---|---|---|
| **Android Studio** (versión reciente) | Abrir y ejecutar la app | https://developer.android.com/studio |
| **XAMPP** (con PHP 8) | Servidor Apache + MySQL | https://www.apachefriends.org |
| **Git** (opcional) | Descargar el proyecto | https://git-scm.com |

Android Studio ya trae el JDK y el emulador, no hay que instalar nada más.

### 1. Descargar el proyecto

Con Git:

```
git clone https://github.com/Ivankirito22/Sprint-03-Login.git
```

o en GitHub: botón verde **Code → Download ZIP** y descomprimir.

### 2. Preparar el servidor (XAMPP)

1. Abrir el panel de **XAMPP** y darle a **Start** en **Apache** y en **MySQL**.
2. Hacer doble clic en **`iniciar_backend.bat`** (está en la carpeta principal del proyecto).
   Copia la API a `C:\xampp\htdocs\freshmarket_api` y crea la base de datos con los 17 productos.
3. Se abre el navegador con `http://localhost/freshmarket_api/productos.php`.
   Si sale un JSON con productos, el servidor está listo.

> ¿XAMPP en otra carpeta? El script te pregunta la ruta. ¿Prefieres hacerlo a mano?
> Copia `backend_php` a `htdocs` con el nombre `freshmarket_api` e importa `backend_php/freshmarket_db.sql`
> desde phpMyAdmin (pestaña *Importar*).

### 3. Abrir la app en Android Studio

1. **File → Open** y elegir la carpeta del proyecto (la que tiene `settings.gradle`).
2. Esperar a que termine el **Gradle Sync** (la primera vez tarda unos minutos, descarga dependencias).
   - Si pide **Gradle JVM** y da error de versión: *Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK* → elegir el **JDK 21 / jbr** de Android Studio.
3. Crear un emulador si no hay ninguno: **Device Manager → Create Device** (cualquier Pixel con Android 10 o superior).
4. Darle al botón verde **Run ▶**.

La app ya apunta a `http://10.0.2.2/freshmarket_api/` (así ve el emulador el `localhost` del PC), no hay que tocar nada.

### Si se quiere probar en un móvil de verdad

1. PC y móvil en el **mismo WiFi**.
2. Mirar la IP del PC (`ipconfig` → *Dirección IPv4*).
3. En `app/src/main/java/com/freshmarket/app/network/ApiClient.java` cambiar `BASE_URL` por `http://IP_DEL_PC/freshmarket_api/`.
4. Si Windows pregunta por el firewall al arrancar Apache, permitir el acceso en redes privadas.

---

## Si algo falla

| Problema | Solución |
|---|---|
| La app dice que no hay conexión / error de red | Comprobar que Apache y MySQL están en verde en XAMPP y que `http://localhost/freshmarket_api/productos.php` funciona en el navegador. |
| `iniciar_backend.bat` dice que no puede importar la base de datos | MySQL no está arrancado, o tiene contraseña. Importar `backend_php/freshmarket_db.sql` desde phpMyAdmin. |
| Apache no arranca | Otro programa usa el puerto 80 (Skype, IIS...). Cerrarlo o cambiar el puerto en XAMPP. |
| Gradle se queja de una versión de Java | Usar el JDK 21 que trae Android Studio (ver paso 3). |
| Gradle dice *"project path contains non-ASCII characters"* | Ya está solucionado con `android.overridePathCheck=true` en `gradle.properties`. |
| Salen cuadros grises en vez de fotos | Falta la carpeta `img` dentro de `htdocs/freshmarket_api`. Volver a ejecutar `iniciar_backend.bat`. |
| Quiero dejar la base de datos como al principio | Volver a ejecutar `iniciar_backend.bat` (borra los pedidos y repone el stock). |

---

## Estructura

```
FreshMarket/
├── app/                      App Android
│   └── src/main/java/com/freshmarket/app/
│       ├── MainActivity.java         Activity + menú de abajo
│       ├── model/                    Producto, ItemCarrito, Pedido, LineaPedido, PedidoRequest
│       ├── database/                 SQLite: FreshMarketDbHelper, CarritoDao, FavoritosDao
│       ├── network/                  Retrofit: ApiClient, ApiService y respuestas
│       ├── ui/                       CartViewModel
│       ├── ui/fragments/             Catálogo, Carrito, Pedidos (+ BottomSheet), Favoritos
│       ├── ui/adapters/              Adapters de los RecyclerView
│       └── util/                     Formato y Mensajes
├── backend_php/              API: config.php, productos.php, crear_pedido.php,
│                             historial_pedidos.php, freshmarket_db.sql, datos_prueba.sql e img/
├── docs/                     Memoria (Word y PDF, 4 páginas) y capturas de pantalla
├── PRUEBAS.md                Pruebas hechas y lista para probar a mano
├── iniciar_backend.bat       Prepara XAMPP y la base de datos con un clic
└── README.md
```

## Datos de prueba (opcional)

Para probar casos límite (stock 1, stock 0, precio 0,01 €, precio 9999,99 €) importa también `backend_php/datos_prueba.sql` desde phpMyAdmin, después de `freshmarket_db.sql`.
La lista de pruebas está en [PRUEBAS.md](PRUEBAS.md).

## API

| Método | Archivo | Qué hace |
|---|---|---|
| GET | `productos.php?categoria=&q=` | Productos con stock |
| POST | `crear_pedido.php` | Crea un pedido (transacción, comprueba stock, 201 + `pedido_id`) |
| GET | `historial_pedidos.php?cliente=` | Pedidos de un cliente con sus líneas |

`crear_pedido.php` responde con `pedido_id`, `base`, `iva` y `total` (base + IVA 10 %).
Los errores se devuelven como `{"estado":"error","mensaje":"..."}` con código 400, 404, 405, 409 o 500.
El servidor recalcula precios y total con los datos de MySQL, no se fía de lo que manda el móvil.

## Versiones

El historial está dividido por versiones para ver cómo fue creciendo el proyecto. Cada versión es un commit y tiene su rama:

| Rama | Qué añade |
|---|---|
| `version-0.1` | Proyecto Android base: Gradle, manifiesto, temas y modelos |
| `version-0.2` | Backend PHP + base de datos MySQL + imágenes |
| `version-0.3` | Base de datos local (SQLite) y conexión con la API (Retrofit) |
| `version-0.4` | Pantalla de catálogo y menú de navegación |
| `version-0.5` | Carrito, pedidos, favoritos y detalle del pedido |
| `version-1.0` | README, script del servidor, memoria y capturas |
| `version-2.0` | **Versión final**: ajustes según la guía del profe (IVA, límite de stock, migración de SQLite), datos de prueba, pruebas y memoria de 4 páginas |

La versión final es la rama `main` (igual que `version-2.0`): es la que hay que usar para ejecutar la app.
Las anteriores son fases intermedias y no compilan por sí solas. Para verlas: `git checkout version-0.3`, por ejemplo.

## Notas

- Los precios del catálogo van **sin IVA**. El carrito calcula: base imponible = suma de subtotales, IVA = 10 % de la base y total = base + IVA. El servidor repite el cálculo y es el que manda.
- El tráfico HTTP sin cifrar está permitido con `usesCleartextTraffic` (solo para desarrollo en local).
