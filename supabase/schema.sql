-- ============================================================================
-- ZAFM Worship — Supabase Database Schema & Row Level Security (RLS)
-- ============================================================================
-- Run this script once in your Supabase Dashboard -> SQL Editor.
--
-- After running this script and creating your admin account in the app
-- (or in Supabase Dashboard -> Authentication -> Users), promote your
-- account to admin with:
--
--   update public.profiles
--   set role = 'admin'
--   where lower(email) = lower('your-admin-email@example.com');
--
-- Security model:
--   - Public (anon / authenticated members) can READ only published programs,
--     published announcements, active ministries, and app_content.
--   - Only authenticated users with profiles.role = 'admin' can INSERT, UPDATE,
--     DELETE, or view draft records.
--   - Users cannot self-escalate their own profiles.role.
-- ============================================================================

create extension if not exists "pgcrypto";

-- ----------------------------------------------------------------------------
-- 1. Profiles & Admin Role Helper
-- ----------------------------------------------------------------------------
create table if not exists public.profiles (
    id uuid primary key references auth.users (id) on delete cascade,
    email text not null,
    full_name text not null default '',
    role text not null default 'member' check (role in ('admin', 'member')),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

alter table public.profiles enable row level security;

create or replace function public.is_admin()
returns boolean
language sql
stable
security definer
set search_path = public
as $$
    select exists (
        select 1
        from public.profiles
        where id = auth.uid()
          and role = 'admin'
    );
$$;

revoke all on function public.is_admin() from public;
grant execute on function public.is_admin() to anon, authenticated;

-- Automatically create a member profile whenever a new Supabase Auth user signs up.
create or replace function public.handle_new_user()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
begin
    insert into public.profiles (id, email, full_name, role)
    values (
        new.id,
        coalesce(new.email, ''),
        coalesce(new.raw_user_meta_data ->> 'full_name', ''),
        'member'
    )
    on conflict (id) do update
    set email = excluded.email,
        updated_at = now();
    return new;
end;
$$;

drop trigger if exists on_auth_user_created on auth.users;
create trigger on_auth_user_created
    after insert on auth.users
    for each row execute function public.handle_new_user();

drop policy if exists "profiles_select_own_or_admin" on public.profiles;
create policy "profiles_select_own_or_admin"
    on public.profiles
    for select
    using (auth.uid() = id or public.is_admin());

drop policy if exists "profiles_update_own_non_role" on public.profiles;
create policy "profiles_update_own_non_role"
    on public.profiles
    for update
    using (auth.uid() = id)
    with check (
        auth.uid() = id
        and role = (select role from public.profiles where id = auth.uid())
    );

-- ----------------------------------------------------------------------------
-- 2. Programs & Events
-- ----------------------------------------------------------------------------
create table if not exists public.programs (
    id uuid primary key default gen_random_uuid(),
    title text not null check (char_length(trim(title)) between 1 and 140),
    description text not null default '',
    category text not null default 'Worship'
        check (category in ('Worship', 'Youth', 'Prayer', 'Outreach', 'Special')),
    status text not null default 'draft'
        check (status in ('draft', 'published')),
    start_at timestamptz not null,
    end_at timestamptz,
    location text not null default '',
    speaker_or_host text not null default '',
    contact_info text not null default '',
    banner_url text not null default ''
        check (banner_url = '' or banner_url ~* '^https?://'),
    is_featured boolean not null default false,
    created_by uuid references auth.users (id) on delete set null default auth.uid(),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create index if not exists idx_programs_status_start
    on public.programs (status, start_at asc);

alter table public.programs enable row level security;

drop policy if exists "programs_select_published_or_admin" on public.programs;
create policy "programs_select_published_or_admin"
    on public.programs
    for select
    using (status = 'published' or public.is_admin());

drop policy if exists "programs_insert_admin" on public.programs;
create policy "programs_insert_admin"
    on public.programs
    for insert
    with check (public.is_admin());

drop policy if exists "programs_update_admin" on public.programs;
create policy "programs_update_admin"
    on public.programs
    for update
    using (public.is_admin())
    with check (public.is_admin());

drop policy if exists "programs_delete_admin" on public.programs;
create policy "programs_delete_admin"
    on public.programs
    for delete
    using (public.is_admin());

-- ----------------------------------------------------------------------------
-- 3. Announcements
-- ----------------------------------------------------------------------------
create table if not exists public.announcements (
    id uuid primary key default gen_random_uuid(),
    title text not null check (char_length(trim(title)) between 1 and 140),
    body text not null default '',
    priority text not null default 'normal' check (priority in ('normal', 'urgent')),
    is_published boolean not null default false,
    expires_at timestamptz,
    created_by uuid references auth.users (id) on delete set null default auth.uid(),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

alter table public.announcements enable row level security;

drop policy if exists "announcements_select_published_or_admin" on public.announcements;
create policy "announcements_select_published_or_admin"
    on public.announcements
    for select
    using (
        (is_published = true and (expires_at is null or expires_at > now()))
        or public.is_admin()
    );

drop policy if exists "announcements_insert_admin" on public.announcements;
create policy "announcements_insert_admin"
    on public.announcements
    for insert
    with check (public.is_admin());

drop policy if exists "announcements_update_admin" on public.announcements;
create policy "announcements_update_admin"
    on public.announcements
    for update
    using (public.is_admin())
    with check (public.is_admin());

drop policy if exists "announcements_delete_admin" on public.announcements;
create policy "announcements_delete_admin"
    on public.announcements
    for delete
    using (public.is_admin());

-- ----------------------------------------------------------------------------
-- 4. Ministries ("Join a Ministry")
-- ----------------------------------------------------------------------------
create table if not exists public.ministries (
    id uuid primary key default gen_random_uuid(),
    name text not null check (char_length(trim(name)) between 1 and 100),
    leader_name text not null default '',
    meeting_schedule text not null default '',
    description text not null default '',
    contact_info text not null default '',
    is_active boolean not null default true,
    sort_order integer not null default 0,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

alter table public.ministries enable row level security;

drop policy if exists "ministries_select_active_or_admin" on public.ministries;
create policy "ministries_select_active_or_admin"
    on public.ministries
    for select
    using (is_active = true or public.is_admin());

drop policy if exists "ministries_insert_admin" on public.ministries;
create policy "ministries_insert_admin"
    on public.ministries
    for insert
    with check (public.is_admin());

drop policy if exists "ministries_update_admin" on public.ministries;
create policy "ministries_update_admin"
    on public.ministries
    for update
    using (public.is_admin())
    with check (public.is_admin());

drop policy if exists "ministries_delete_admin" on public.ministries;
create policy "ministries_delete_admin"
    on public.ministries
    for delete
    using (public.is_admin());

-- ----------------------------------------------------------------------------
-- 5. Global App Content (Daily Scripture & Ministry Motto)
-- ----------------------------------------------------------------------------
create table if not exists public.app_content (
    id text primary key default 'default',
    daily_verse_quote text not null default '',
    daily_verse_ref text not null default '',
    church_motto text not null default 'Faith Moves Mountains',
    updated_by uuid references auth.users (id) on delete set null,
    updated_at timestamptz not null default now()
);

alter table public.app_content enable row level security;

drop policy if exists "app_content_select_public" on public.app_content;
create policy "app_content_select_public"
    on public.app_content
    for select
    using (true);

drop policy if exists "app_content_insert_admin" on public.app_content;
create policy "app_content_insert_admin"
    on public.app_content
    for insert
    with check (public.is_admin());

drop policy if exists "app_content_update_admin" on public.app_content;
create policy "app_content_update_admin"
    on public.app_content
    for update
    using (public.is_admin())
    with check (public.is_admin());

insert into public.app_content (id, daily_verse_quote, daily_verse_ref, church_motto)
values (
    'default',
    'For with God nothing shall be impossible.',
    'Luke 1:37',
    'Faith Moves Mountains'
)
on conflict (id) do nothing;

-- ----------------------------------------------------------------------------
-- 6. Shared updated_at trigger
-- ----------------------------------------------------------------------------
create or replace function public.touch_updated_at()
returns trigger
language plpgsql
as $$
begin
    new.updated_at = now();
    return new;
end;
$$;

drop trigger if exists trg_profiles_updated on public.profiles;
create trigger trg_profiles_updated before update on public.profiles
    for each row execute function public.touch_updated_at();

drop trigger if exists trg_programs_updated on public.programs;
create trigger trg_programs_updated before update on public.programs
    for each row execute function public.touch_updated_at();

drop trigger if exists trg_announcements_updated on public.announcements;
create trigger trg_announcements_updated before update on public.announcements
    for each row execute function public.touch_updated_at();

drop trigger if exists trg_ministries_updated on public.ministries;
create trigger trg_ministries_updated before update on public.ministries
    for each row execute function public.touch_updated_at();

drop trigger if exists trg_app_content_updated on public.app_content;
create trigger trg_app_content_updated before update on public.app_content
    for each row execute function public.touch_updated_at();
