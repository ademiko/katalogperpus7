<?php
/**
 * POST /api/buku_ubah.php
 * Mengubah data buku yang sudah ada, dengan unggah foto sampul baru opsional.
 */

declare(strict_types=1);

require_once __DIR__ . '/config.php';

require_method('POST');

$input = get_request_input();
$id = filter_var($input['id'] ?? null, FILTER_VALIDATE_INT);
if ($id === false || $id <= 0) {
    json_response(false, null, 'ID buku tidak valid', 422);
}

// Ambil data lama terlebih dahulu untuk verifikasi & penghapusan sampul lama
[$getCode, $existingList] = sb_request('GET', "/rest/v1/buku?id=eq.$id&select=*");
if ($getCode < 200 || $getCode >= 300 || !is_array($existingList)) {
    json_response(false, null, 'Gagal memeriksa data buku', 502);
}
if (empty($existingList)) {
    json_response(false, null, 'Buku tidak ditemukan', 404);
}
$existing = $existingList[0];

// Gabungkan nilai baru dengan nilai lama jika ada field yang tidak dikirim
$merged = [
    'judul_buku'       => array_key_exists('judul_buku', $input) ? $input['judul_buku'] : $existing['judul_buku'],
    'tahun_terbit'     => array_key_exists('tahun_terbit', $input) ? $input['tahun_terbit'] : $existing['tahun_terbit'],
    'jumlah_eksemplar' => array_key_exists('jumlah_eksemplar', $input) ? $input['jumlah_eksemplar'] : $existing['jumlah_eksemplar'],
];
$validated = validate_buku_input($merged);

$newFotoUrl = null;
$fotoUrlToSave = $existing['foto_sampul'] ?? null;
if (!empty($_FILES['foto_sampul']['tmp_name'])) {
    $newFotoUrl = sb_upload_sampul($_FILES['foto_sampul']);
    $fotoUrlToSave = $newFotoUrl;
}

$payload = [
    'judul_buku'       => $validated['judul_buku'],
    'tahun_terbit'     => $validated['tahun_terbit'],
    'jumlah_eksemplar' => $validated['jumlah_eksemplar'],
    'foto_sampul'      => $fotoUrlToSave,
];

[$patchCode, $data] = sb_request(
    'PATCH',
    "/rest/v1/buku?id=eq.$id",
    json_encode($payload, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES),
    ['Content-Type: application/json', 'Prefer: return=representation']
);

if ($patchCode < 200 || $patchCode >= 300 || !is_array($data) || empty($data[0])) {
    if ($newFotoUrl !== null) {
        sb_delete_sampul($newFotoUrl);
    }
    json_response(false, null, 'Gagal memperbarui data buku', 502);
}

// Hapus sampul lama jika berhasil diganti dengan foto baru
if ($newFotoUrl !== null && !empty($existing['foto_sampul'])) {
    sb_delete_sampul((string)$existing['foto_sampul']);
}

json_response(true, $data[0], 'Buku berhasil diperbarui');
