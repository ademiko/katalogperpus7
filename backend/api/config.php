<?php
/**
 * Konfigurasi & helper utama backend REST API KatalogPerpus.
 *
 * Untuk produksi, simpan kredensial di environment variable
 * (SUPABASE_URL, SUPABASE_SERVICE_ROLE_KEY, KATALOGPERPUS_APP_TOKEN)
 * atau di file `api/config.local.php` yang di-gitignore.
 */

declare(strict_types=1);

$localConfig = __DIR__ . '/config.local.php';
if (is_file($localConfig)) {
    require_once $localConfig;
}

if (!defined('SUPABASE_URL')) {
    define('SUPABASE_URL', rtrim((string)(getenv('SUPABASE_URL') ?: 'https://xxxx.supabase.co'), '/'));
}
if (!defined('SUPABASE_KEY')) {
    define('SUPABASE_KEY', (string)(getenv('SUPABASE_SERVICE_ROLE_KEY') ?: 'SERVICE_ROLE_KEY'));
}
if (!defined('APP_TOKEN')) {
    define('APP_TOKEN', (string)(getenv('KATALOGPERPUS_APP_TOKEN') ?: 'token-rahasia-aplikasi'));
}

const MAX_FOTO_BYTES = 2 * 1024 * 1024; // 2 MB
const ALLOWED_FOTO_MIME = [
    'image/jpeg' => '.jpg',
    'image/png'  => '.png',
];

header('Content-Type: application/json; charset=utf-8');

/**
 * Mengirim respons JSON dan menghentikan eksekusi skrip.
 */
function json_response(bool $status, $data = null, ?string $pesan = null, int $httpCode = 200): void
{
    http_response_code($httpCode);
    $payload = ['status' => $status];
    if ($data !== null || $status === true) {
        $payload['data'] = $data;
    }
    if ($pesan !== null && $pesan !== '') {
        $payload['pesan'] = $pesan;
    }
    echo json_encode($payload, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);
    exit;
}

/**
 * Memastikan metode HTTP sesuai dengan yang diizinkan endpoint.
 */
function require_method(string $expected): void
{
    $method = strtoupper($_SERVER['REQUEST_METHOD'] ?? 'GET');
    if ($method !== strtoupper($expected)) {
        json_response(false, null, 'Metode tidak diizinkan', 405);
    }
}

/**
 * Memvalidasi header X-App-Token secara timing-safe.
 */
function require_app_token(): void
{
    $provided = (string)($_SERVER['HTTP_X_APP_TOKEN'] ?? '');
    if ($provided === '' || !hash_equals(APP_TOKEN, $provided)) {
        json_response(false, null, 'Tidak diizinkan', 401);
    }
}

/**
 * Mengirim request HTTP ke Supabase REST atau Storage API menggunakan cURL.
 *
 * @return array{0: int, 1: mixed} [httpStatusCode, decodedJsonOrNull]
 */
function sb_request(string $method, string $path, $body = null, array $extraHeaders = []): array
{
    $ch = curl_init(SUPABASE_URL . $path);
    $headers = array_merge([
        'apikey: ' . SUPABASE_KEY,
        'Authorization: Bearer ' . SUPABASE_KEY,
    ], $extraHeaders);

    $options = [
        CURLOPT_CUSTOMREQUEST  => strtoupper($method),
        CURLOPT_RETURNTRANSFER => true,
        CURLOPT_HTTPHEADER     => $headers,
        CURLOPT_CONNECTTIMEOUT => 10,
        CURLOPT_TIMEOUT        => 20,
    ];
    if ($body !== null) {
        $options[CURLOPT_POSTFIELDS] = $body;
    }

    curl_setopt_array($ch, $options);
    $res  = curl_exec($ch);
    $err  = curl_errno($ch);
    $code = (int)curl_getinfo($ch, CURLINFO_HTTP_CODE);
    curl_close($ch);

    if ($err !== 0 || $res === false) {
        return [0, null];
    }

    $decoded = json_decode($res, true);
    return [$code, $decoded];
}

/**
 * Mengambil input request dari $_POST atau JSON body.
 */
function get_request_input(): array
{
    if (!empty($_POST)) {
        return $_POST;
    }
    $raw = file_get_contents('php://input');
    if ($raw !== false && trim($raw) !== '') {
        $json = json_decode($raw, true);
        if (is_array($json)) {
            return $json;
        }
    }
    return [];
}

/**
 * Memvalidasi field buku (judul_buku, tahun_terbit, jumlah_eksemplar).
 *
 * @return array{judul_buku: string, tahun_terbit: int, jumlah_eksemplar: int}
 */
function validate_buku_input(array $input): array
{
    $judul = trim((string)($input['judul_buku'] ?? ''));
    $tahunRaw = $input['tahun_terbit'] ?? null;
    $stokRaw  = $input['jumlah_eksemplar'] ?? null;

    $tahun = filter_var($tahunRaw, FILTER_VALIDATE_INT);
    $stok  = filter_var($stokRaw, FILTER_VALIDATE_INT);
    $maxTahun = (int)date('Y');

    if ($judul === '') {
        json_response(false, null, 'Judul buku wajib diisi', 422);
    }
    if ($tahun === false || $tahun < 1000 || $tahun > $maxTahun) {
        json_response(false, null, "Tahun terbit harus antara 1000 dan $maxTahun", 422);
    }
    if ($stok === false || $stok < 0) {
        json_response(false, null, 'Jumlah eksemplar minimal 0', 422);
    }

    return [
        'judul_buku'       => $judul,
        'tahun_terbit'     => $tahun,
        'jumlah_eksemplar' => $stok,
    ];
}

/**
 * Mengunggah foto sampul ke Supabase Storage bucket `sampul`.
 */
function sb_upload_sampul(array $file): string
{
    if (($file['error'] ?? UPLOAD_ERR_NO_FILE) !== UPLOAD_ERR_OK || empty($file['tmp_name'])) {
        json_response(false, null, 'Gagal menerima file foto sampul', 422);
    }

    if (($file['size'] ?? 0) > MAX_FOTO_BYTES) {
        json_response(false, null, 'Foto harus JPG/PNG maksimal 2 MB', 422);
    }

    $mime = mime_content_type($file['tmp_name']);
    if (!is_string($mime) || !isset(ALLOWED_FOTO_MIME[$mime])) {
        json_response(false, null, 'Foto harus JPG/PNG maksimal 2 MB', 422);
    }

    $ext  = ALLOWED_FOTO_MIME[$mime];
    $nama = 'sampul_' . bin2hex(random_bytes(8)) . $ext;
    $data = file_get_contents($file['tmp_name']);
    if ($data === false) {
        json_response(false, null, 'Gagal membaca file foto sampul', 500);
    }

    [$code, $_] = sb_request(
        'POST',
        "/storage/v1/object/sampul/$nama",
        $data,
        ["Content-Type: $mime", 'x-upsert: true']
    );

    if ($code < 200 || $code >= 300) {
        json_response(false, null, 'Gagal mengunggah foto sampul ke penyimpanan', 502);
    }

    return SUPABASE_URL . "/storage/v1/object/public/sampul/$nama";
}

/**
 * Menghapus file sampul dari Supabase Storage berdasarkan URL publiknya.
 */
function sb_delete_sampul(?string $url): void
{
    if ($url === null || $url === '') {
        return;
    }
    $path = parse_url($url, PHP_URL_PATH);
    if (!is_string($path)) {
        return;
    }
    $prefix = '/storage/v1/object/public/sampul/';
    $pos = strpos($path, $prefix);
    if ($pos === false) {
        return;
    }
    $namaFile = substr($path, $pos + strlen($prefix));
    if ($namaFile === '' || str_contains($namaFile, '..')) {
        return;
    }
    sb_request('DELETE', '/storage/v1/object/sampul/' . rawurlencode($namaFile));
}

if (!defined('KATALOGPERPUS_SKIP_AUTH')) {
    require_app_token();
}
