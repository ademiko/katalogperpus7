<?php
/**
 * GET /api/buku_detail.php?id={id}
 * Mengambil detail satu buku berdasarkan ID.
 */

declare(strict_types=1);

require_once __DIR__ . '/config.php';

require_method('GET');

$id = filter_var($_GET['id'] ?? null, FILTER_VALIDATE_INT);
if ($id === false || $id <= 0) {
    json_response(false, null, 'ID buku tidak valid', 422);
}

[$code, $data] = sb_request('GET', "/rest/v1/buku?id=eq.$id&select=*");

if ($code < 200 || $code >= 300 || !is_array($data)) {
    json_response(false, null, 'Gagal mengambil detail buku dari database', 502);
}

if (empty($data)) {
    json_response(false, null, 'Buku tidak ditemukan', 404);
}

json_response(true, $data[0]);
