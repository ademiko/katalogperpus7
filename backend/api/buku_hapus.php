<?php
/**
 * POST /api/buku_hapus.php
 * Menghapus buku dari database beserta file foto sampulnya di Storage.
 * Khusus admin (header X-Admin-Token).
 */

declare(strict_types=1);

require_once __DIR__ . '/config.php';

require_method('POST');
require_admin();

$input = get_request_input();
$id = filter_var($input['id'] ?? null, FILTER_VALIDATE_INT);
if ($id === false || $id <= 0) {
    json_response(false, null, 'ID buku tidak valid', 422);
}

[$getCode, $existingList] = sb_request('GET', "/rest/v1/buku?id=eq.$id&select=id,foto_sampul");
if ($getCode < 200 || $getCode >= 300 || !is_array($existingList)) {
    json_response(false, null, 'Gagal memeriksa data buku', 502);
}
if (empty($existingList)) {
    json_response(false, null, 'Buku tidak ditemukan', 404);
}
$existing = $existingList[0];

[$delCode, $_] = sb_request('DELETE', "/rest/v1/buku?id=eq.$id");
if ($delCode < 200 || $delCode >= 300) {
    json_response(false, null, 'Gagal menghapus buku dari database', 502);
}

if (!empty($existing['foto_sampul'])) {
    sb_delete_sampul((string)$existing['foto_sampul']);
}

json_response(true, null, 'Buku berhasil dihapus');
