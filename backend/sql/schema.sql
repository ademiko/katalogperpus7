-- ============================================================================
-- KatalogPerpus - Supabase PostgreSQL Schema & Storage Setup
-- Jalankan skrip ini di SQL Editor pada dashboard Supabase Anda.
-- ============================================================================

-- 1. Tabel utama: buku
create table if not exists public.buku (
    id bigint generated always as identity primary key,
    judul_buku text not null,
    tahun_terbit smallint not null check (tahun_terbit between 1000 and 2100),
    jumlah_eksemplar integer not null default 0 check (jumlah_eksemplar >= 0),
    foto_sampul text,
    dibuat_pada timestamptz not null default now()
);

-- 2. Indeks pencarian judul (case-insensitive)
create index if not exists idx_buku_judul on public.buku (lower(judul_buku));

-- 3. Aktifkan Row Level Security (RLS) tanpa policy:
-- Akses anon/public ditolak, hanya service_role (dipakai backend PHP) yang diizinkan.
alter table public.buku enable row level security;

-- 4. Storage Bucket: sampul (akses baca publik untuk Glide di Android)
insert into storage.buckets (id, name, public)
values ('sampul', 'sampul', true)
on conflict (id) do update set public = true;
