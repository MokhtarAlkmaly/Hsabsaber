-- ============================================================
-- حاسب صابر — مخطط قاعدة بيانات Supabase
-- شغّل هذا الملف في: Supabase Dashboard → SQL Editor → New query
-- ============================================================

-- جدول الأصناف
create table if not exists public.items (
  id         text primary key,
  name       text not null default '',
  date       text not null default '',          -- yyyy-MM-dd
  buy        double precision not null default 0,
  units      double precision not null default 0,
  unit       double precision not null default 0,
  m_type     text not null default 'pct',       -- pct | amt
  m_val      double precision not null default 0,
  sell       double precision not null default 0,
  p_unit     double precision not null default 0,
  profit     double precision not null default 0,
  sales      double precision not null default 0,
  margin     double precision not null default 0,
  roi        double precision not null default 0,
  updated_at bigint not null default 0,         -- epoch millis
  deleted    boolean not null default false
);

-- جدول خيارات المقارنة
create table if not exists public.compare_options (
  id         text primary key,
  name       text not null default '',
  buy        double precision not null default 0,
  units      double precision not null default 0,
  unit       double precision not null default 0,
  m_type     text not null default 'pct',
  m_val      double precision not null default 0,
  sell       double precision not null default 0,
  p_unit     double precision not null default 0,
  profit     double precision not null default 0,
  sales      double precision not null default 0,
  margin     double precision not null default 0,
  roi        double precision not null default 0,
  updated_at bigint not null default 0,
  deleted    boolean not null default false
);

-- فهارس للاتصال بالمزامنة
create index if not exists items_updated_at_idx      on public.items (updated_at);
create index if not exists compare_updated_at_idx    on public.compare_options (updated_at);

-- ===== سياسات الأمان (RLS) =====
-- تطبيق شخصي: نسمح للمفتاح العام (anon) بالقراءة والكتابة.
-- ⚠️ إذا أردت تطبيقاً عاماً لاحقاً: أضف المصادقة (Auth) وقيّد السياسات بـ auth.uid().
alter table public.items           enable row level security;
alter table public.compare_options enable row level security;

drop policy if exists "anon_all_items" on public.items;
create policy "anon_all_items"
  on public.items for all
  using (true) with check (true);

drop policy if exists "anon_all_compare" on public.compare_options;
create policy "anon_all_compare"
  on public.compare_options for all
  using (true) with check (true);
