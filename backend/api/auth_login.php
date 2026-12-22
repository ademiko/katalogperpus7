<?php
/**
 * POST /api/auth_login.php
 * Login admin. Body: username, password.
 */

declare(strict_types=1);

require_once __DIR__ . '/config.php';

require_method('POST');

if (!auth_configured()) {
    json_response(false, null, 'Akun admin belum dikonfigurasi di server', 503);
}

$input = get_request_input();
$username = strtolower(trim((string)($input['username'] ?? '')));
$password = (string)($input['password'] ?? '');

$validUsernames = ['admin', 'admin@gmail.com', strtolower(ADMIN_USERNAME)];
$userOk = in_array($username, $validUsernames, true);
$passOk = password_verify($password, ADMIN_PASSWORD_HASH);

if (!($userOk && $passOk)) {
    usleep(500000);
    json_response(false, null, 'Username atau password salah', 401);
}

[$token, $exp] = issue_admin_token();
json_response(true, ['token' => $token, 'role' => 'admin', 'expires_at' => $exp], 'Login berhasil');
