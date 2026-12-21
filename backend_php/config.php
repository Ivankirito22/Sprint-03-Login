<?php
/**
 * config.php - Conexión PDO a MySQL y utilidades comunes de la API FreshMarket.
 * Todos los endpoints hacen require_once de este fichero.
 */

// --- Parámetros de conexión (XAMPP por defecto: root sin contraseña) ---
const DB_HOST = '127.0.0.1';
const DB_NAME = 'freshmarket_db';
const DB_USER = 'root';
const DB_PASS = '';

header('Content-Type: application/json; charset=UTF-8');

/** Devuelve una conexión PDO con errores por excepción y sentencias preparadas reales. */
function conectar(): PDO
{
    $dsn = 'mysql:host=' . DB_HOST . ';dbname=' . DB_NAME . ';charset=utf8mb4';
    return new PDO($dsn, DB_USER, DB_PASS, [
        PDO::ATTR_ERRMODE            => PDO::ERRMODE_EXCEPTION,
        PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
        PDO::ATTR_EMULATE_PREPARES   => false,
    ]);
}

/** Envía una respuesta JSON con el código HTTP indicado y termina el script. */
function responder(int $codigoHttp, array $datos): void
{
    http_response_code($codigoHttp);
    echo json_encode($datos, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);
    exit;
}

/** Respuesta de error uniforme: {"estado":"error","mensaje":"..."} */
function responder_error(int $codigoHttp, string $mensaje): void
{
    responder($codigoHttp, ['estado' => 'error', 'mensaje' => $mensaje]);
}

/** Corta la petición si el método HTTP no es el esperado. */
function exigir_metodo(string $metodo): void
{
    if ($_SERVER['REQUEST_METHOD'] !== $metodo) {
        header('Allow: ' . $metodo);
        responder_error(405, "Método no permitido. Usa $metodo.");
    }
}

/**
 * Devuelve la URL absoluta de una imagen. En la BBDD se guarda la ruta relativa (img/leche.png);
 * se completa con el host de la petición (10.0.2.2 en el emulador, la IP del PC en un móvil real).
 */
function url_imagen(?string $ruta): string
{
    if ($ruta === null || $ruta === '') { return ''; }
    if (preg_match('#^https?://#i', $ruta)) { return $ruta; }
    $esquema = (!empty($_SERVER['HTTPS']) && $_SERVER['HTTPS'] !== 'off') ? 'https' : 'http';
    $host = $_SERVER['HTTP_HOST'] ?? 'localhost';
    $base = rtrim(str_replace('\\', '/', dirname($_SERVER['SCRIPT_NAME'] ?? '/')), '/');
    return $esquema . '://' . $host . $base . '/' . ltrim($ruta, '/');
}
