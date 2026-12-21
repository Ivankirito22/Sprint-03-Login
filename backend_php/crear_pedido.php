<?php
/**
 * POST /crear_pedido.php
 * Cuerpo JSON: { cliente_nombre, direccion, total, lineas:[{producto_id,cantidad,precio_unitario}] }
 *
 * Todo ocurre dentro de UNA transacción:
 *   1) Se bloquea y valida el stock de cada producto (SELECT ... FOR UPDATE).
 *   2) Se inserta la cabecera en 'pedidos'.
 *   3) Se insertan las líneas en 'lineas_pedido' y se descuenta el stock.
 * Si algo falla se hace ROLLBACK y no se guarda nada.
 *
 * Seguridad: el precio y el total (base + IVA 10 %) se recalculan en el servidor con los precios
 * de la BBDD; el 'total' y 'precio_unitario' que manda el cliente NO se fían.
 */
require_once __DIR__ . '/config.php';
exigir_metodo('POST');

$entrada = json_decode(file_get_contents('php://input'), true);
if (!is_array($entrada)) {
    responder_error(400, 'El cuerpo de la petición no es un JSON válido.');
}

$cliente   = trim((string)($entrada['cliente_nombre'] ?? ''));
$direccion = trim((string)($entrada['direccion'] ?? ''));
$lineas    = $entrada['lineas'] ?? null;

if ($cliente === '' || mb_strlen($cliente) > 100) {
    responder_error(400, 'El nombre del cliente es obligatorio (máx. 100 caracteres).');
}
if (mb_strlen($direccion) > 200) {
    responder_error(400, 'La dirección no puede superar 200 caracteres.');
}
if (!is_array($lineas) || count($lineas) === 0) {
    responder_error(400, 'El pedido debe incluir al menos una línea.');
}

// Normalizar y validar líneas (sumando cantidades si un producto viene repetido)
$cantidades = [];
foreach ($lineas as $l) {
    $pid = filter_var($l['producto_id'] ?? null, FILTER_VALIDATE_INT);
    $cant = filter_var($l['cantidad'] ?? null, FILTER_VALIDATE_INT);
    if ($pid === false || $cant === false || $pid < 1 || $cant < 1) {
        responder_error(400, 'Línea de pedido no válida (producto_id y cantidad deben ser enteros positivos).');
    }
    $cantidades[$pid] = ($cantidades[$pid] ?? 0) + $cant;
}

try {
    $pdo = conectar();
    $pdo->beginTransaction();

    $selProd = $pdo->prepare('SELECT nombre, precio, stock FROM productos WHERE id = :id FOR UPDATE');
    $insLinea = $pdo->prepare(
        'INSERT INTO lineas_pedido (pedido_id, producto_id, cantidad, precio_unitario)
         VALUES (:pedido, :producto, :cantidad, :precio)'
    );
    $updStock = $pdo->prepare('UPDATE productos SET stock = stock - :cantidad WHERE id = :id');

    // 1) Validar stock y calcular total con precios del servidor
    $validadas = [];
    $total = 0.0;
    foreach ($cantidades as $pid => $cant) {
        $selProd->execute([':id' => $pid]);
        $p = $selProd->fetch();
        if (!$p) {
            $pdo->rollBack();
            responder_error(404, "El producto $pid no existe.");
        }
        if ((int)$p['stock'] < $cant) {
            $pdo->rollBack();
            responder_error(409, "Stock insuficiente de '{$p['nombre']}' (quedan {$p['stock']}).");
        }
        $validadas[] = ['id' => $pid, 'cantidad' => $cant, 'precio' => (float)$p['precio']];
        $total += (float)$p['precio'] * $cant;
    }
    // Los precios de la BBDD no llevan IVA: base = suma, IVA = 10 % de la base
    $base  = round($total, 2);
    $iva   = round($base * 0.10, 2);
    $total = round($base + $iva, 2);

    // 2) Cabecera
    $pdo->prepare('INSERT INTO pedidos (cliente_nombre, direccion, total) VALUES (:c, :d, :t)')
        ->execute([':c' => $cliente, ':d' => $direccion, ':t' => $total]);
    $pedidoId = (int)$pdo->lastInsertId();

    // 3) Líneas + descuento de stock
    foreach ($validadas as $v) {
        $insLinea->execute([
            ':pedido' => $pedidoId, ':producto' => $v['id'],
            ':cantidad' => $v['cantidad'], ':precio' => $v['precio'],
        ]);
        $updStock->execute([':cantidad' => $v['cantidad'], ':id' => $v['id']]);
    }

    $pdo->commit();
    responder(201, ['estado' => 'ok', 'pedido_id' => $pedidoId, 'base' => $base, 'iva' => $iva, 'total' => $total]);
} catch (PDOException $e) {
    if (isset($pdo) && $pdo->inTransaction()) {
        $pdo->rollBack();
    }
    responder_error(500, 'No se pudo registrar el pedido.');
}
