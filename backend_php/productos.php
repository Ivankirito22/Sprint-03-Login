<?php
/**
 * GET /productos.php
 * Parámetros opcionales: ?categoria=Lácteos  ?q=leche
 * Devuelve los productos con stock > 0.
 */
require_once __DIR__ . '/config.php';
exigir_metodo('GET');

try {
    $pdo = conectar();

    $sql = 'SELECT id, nombre, descripcion, categoria, precio, stock, imagen_url
            FROM productos WHERE stock > 0';
    $params = [];

    if (isset($_GET['categoria']) && trim($_GET['categoria']) !== '') {
        $sql .= ' AND categoria = :categoria';
        $params[':categoria'] = trim($_GET['categoria']);
    }
    if (isset($_GET['q']) && trim($_GET['q']) !== '') {
        $sql .= ' AND nombre LIKE :q';
        $params[':q'] = '%' . trim($_GET['q']) . '%';
    }
    $sql .= ' ORDER BY categoria, nombre';

    $stmt = $pdo->prepare($sql);
    $stmt->execute($params);

    $productos = array_map(function (array $f): array {
        return [
            'id'          => (int)$f['id'],
            'nombre'      => $f['nombre'],
            'descripcion' => $f['descripcion'],
            'categoria'   => $f['categoria'],
            'precio'      => (float)$f['precio'],
            'stock'       => (int)$f['stock'],
            'imagen_url'  => url_imagen($f['imagen_url']),
        ];
    }, $stmt->fetchAll());

    responder(200, ['estado' => 'ok', 'productos' => $productos]);
} catch (PDOException $e) {
    responder_error(500, 'Error de base de datos.');
}
