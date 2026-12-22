<?php
/**
 * POST /api/buku_tambah.php
 * Menambahkan buku baru beserta unggah foto sampul (opsional).
 * Khusus admin (header X-Admin-Token).
 */

declare(strict_types=1);

require_once __DIR__ . '/config.php';

require_method('POST');
require_admin();

$input = get_request_input();
$validated = validate_buku_input($input);

$fotoUrl = null;
if (!empty($_FILES['foto_sampul']['tmp_name'])) {
    $fotoUrl = sb_upload_sampul($_FILES['foto_sampul']);
}

$payload = [
    'judul_buku'       => $validated['judul_buku'],
    'tahun_terbit'     => $validated['tahun_terbit'],
    'jumlah_eksemplar' => $validated['jumlah_eksemplar'],
    'foto_sampul'      => $fotoUrl,
];

[$code, $data] = sb_request(
    'POST',
    '/rest/v1/buku',
    json_encode($payload, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES),
    ['Content-Type: application/json', 'Prefer: return=representation']
);

if ($code < 200 || $code >= 300 || !is_array($data) || empty($data[0])) {
    if ($fotoUrl !== null) {
        sb_delete_sampul($fotoUrl);
    }
    json_response(false, null, 'Gagal menyimpan buku ke database', 502);
}

json_response(true, $data[0], 'Buku berhasil ditambahkan', 201);
