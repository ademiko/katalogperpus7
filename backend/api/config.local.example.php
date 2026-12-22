<?php
/**
 * Contoh file konfigurasi lokal backend REST API KatalogPerpus.
 * Salin file ini menjadi `config.local.php` di folder api/ lalu isi dengan kredensial Supabase Anda.
 */

define('SUPABASE_URL', 'https://xxxx.supabase.co');
define('SUPABASE_KEY', 'SERVICE_ROLE_KEY_SUPABASE_ANDA');
define('APP_TOKEN', 'token-rahasia-aplikasi');

// --- Konfigurasi Admin (Hasil dari: php backend/tools/buat_admin.php "passwordAnda") ---
define('ADMIN_USERNAME', 'admin@gmail.com');
define('ADMIN_PASSWORD_HASH', '$2y$10$Iu6D14FEQH7Lm75JTrtyzOcyymx8qJ7ONAakbbP7zFbJftdiCvsd6');
define('AUTH_SECRET', 'a4d29e37f10283c79a11f21271182bc815f92271921c6e1189473812741ab022');
