<?php
/**
 * GET /historial_pedidos.php
 * Parámetro opcional: ?cliente=Nombre  (filtra por nombre del cliente)
 * Devuelve los pedidos por fecha descendente, cada uno con sus líneas de detalle.
 */
require_once __DIR__ . '/config.php';
exigir_metodo('GET');

try {
    $pdo = conectar();

    $sql = 'SELECT p.id, p.cliente_nombre, p.direccion, p.total, p.fecha_pedido,
                   COALESCE(SUM(l.cantidad), 0) AS num_articulos
            FROM pedidos p
            LEFT JOIN lineas_pedido l ON l.pedido_id = p.id';
    $params = [];
    if (isset($_GET['cliente']) && trim($_GET['cliente']) !== '') {
        $sql .= ' WHERE p.cliente_nombre LIKE :cliente';
        $params[':cliente'] = '%' . trim($_GET['cliente']) . '%';
    }
    $sql .= ' GROUP BY p.id ORDER BY p.fecha_pedido DESC, p.id DESC';

    $stmt = $pdo->prepare($sql);
    $stmt->execute($params);
    $pedidos = $stmt->fetchAll();

    $selLineas = $pdo->prepare(
        'SELECT l.producto_id, pr.nombre, pr.imagen_url, l.cantidad, l.precio_unitario
         FROM lineas_pedido l
         JOIN productos pr ON pr.id = l.producto_id
         WHERE l.pedido_id = :id
         ORDER BY l.id'
    );

    $salida = [];
    foreach ($pedidos as $p) {
        $selLineas->execute([':id' => $p['id']]);
        $lineas = array_map(function (array $l): array {
            return [
                'producto_id'     => (int)$l['producto_id'],
                'nombre'          => $l['nombre'],
                'imagen_url'      => url_imagen($l['imagen_url']),
                'cantidad'        => (int)$l['cantidad'],
                'precio_unitario' => (float)$l['precio_unitario'],
                'subtotal'        => round((float)$l['precio_unitario'] * (int)$l['cantidad'], 2),
            ];
        }, $selLineas->fetchAll());

        $salida[] = [
            'id'             => (int)$p['id'],
            'cliente_nombre' => $p['cliente_nombre'],
            'direccion'      => $p['direccion'],
            'total'          => (float)$p['total'],
            'fecha_pedido'   => $p['fecha_pedido'],
            'num_articulos'  => (int)$p['num_articulos'],
            'lineas'         => $lineas,
        ];
    }

    responder(200, ['estado' => 'ok', 'pedidos' => $salida]);
} catch (PDOException $e) {
    responder_error(500, 'Error de base de datos.');
}
