<?php
/**
 * GET /api/buku_list.php
 * Mengambil daftar buku dengan opsi pencarian judul (`q`) dan filter status (`status`).
 */

declare(strict_types=1);

require_once __DIR__ . '/config.php';

require_method('GET');

$q      = trim((string)($_GET['q'] ?? ''));
$status = strtolower(trim((string)($_GET['status'] ?? '')));

$path = '/rest/v1/buku?select=*&order=id.desc';

if ($q !== '') {
    $path .= '&judul_buku=ilike.' . rawurlencode('*' . $q . '*');
}

if ($status === 'tersedia') {
    $path .= '&jumlah_eksemplar=gt.0';
} elseif ($status === 'habis') {
    $path .= '&jumlah_eksemplar=eq.0';
}

[$code, $data] = sb_request('GET', $path);

if ($code < 200 || $code >= 300 || !is_array($data)) {
    json_response(false, null, 'Gagal mengambil daftar buku dari database', 502);
}

json_response(true, $data);
