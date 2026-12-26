-- ============================================================================
-- ZAFM Supabase Permission & RLS Repair Script (Safe / Non-Destructive)
-- ============================================================================
-- Paste and run this once in Supabase Dashboard -> SQL Editor to fix:
--   - "permission denied for table profiles" (PostgreSQL error 42501)
--   - Missing table/schema/function grants for anon & authenticated roles
--   - Self-referencing RLS policies on public.profiles
--   - Missing profile rows for users created before the trigger existed
--   - Stale PostgREST schema cache
--
-- This script NEVER drops tables or deletes existing data.
-- ============================================================================

grant usage on schema public to anon, authenticated;
grant all on schema public to service_role;

-- 1. Safe non-recursive role helpers
create or replace function public.is_admin()
returns boolean
language sql
stable
security definer
set search_path = public, pg_temp
as $$
    select exists (
        select 1
        from public.profiles
        where id = (select auth.uid())
          and role = 'admin'
    );
$$;

create or replace function public.current_user_role()
returns text
language sql
stable
security definer
set search_path = public, pg_temp
as $$
    select role
    from public.profiles
    where id = (select auth.uid())
    limit 1;
$$;

revoke all on function public.is_admin() from public;
grant execute on function public.is_admin() to anon, authenticated;

revoke all on function public.current_user_role() from public, anon;
grant execute on function public.current_user_role() to authenticated;

-- Lock down internal trigger helpers from direct API calls
create or replace function public.handle_new_user()
returns trigger
language plpgsql
security definer
set search_path = public, pg_temp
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

revoke all on function public.handle_new_user() from public, anon, authenticated;

drop trigger if exists on_auth_user_created on auth.users;
create trigger on_auth_user_created
    after insert on auth.users
    for each row execute function public.handle_new_user();

create or replace function public.touch_updated_at()
returns trigger
language plpgsql
set search_path = public, pg_temp
as $$
begin
    new.updated_at = now();
    return new;
end;
$$;

revoke all on function public.touch_updated_at() from public, anon, authenticated;

-- 2. Backfill any missing profile rows for existing Auth users
insert into public.profiles (id, email, full_name, role)
select
    u.id,
    coalesce(u.email, ''),
    coalesce(u.raw_user_meta_data ->> 'full_name', ''),
    'member'
from auth.users u
on conflict (id) do nothing;

-- 3. Enable RLS + reset explicit least-privilege grants
alter table public.profiles enable row level security;
revoke all on table public.profiles from public, anon, authenticated;
grant select on table public.profiles to authenticated;
grant update (full_name) on table public.profiles to authenticated;
grant all on table public.profiles to service_role;

alter table public.programs enable row level security;
revoke all on table public.programs from public, anon, authenticated;
grant select on table public.programs to anon, authenticated;
grant insert, update, delete on table public.programs to authenticated;
grant all on table public.programs to service_role;

alter table public.announcements enable row level security;
revoke all on table public.announcements from public, anon, authenticated;
grant select on table public.announcements to anon, authenticated;
grant insert, update, delete on table public.announcements to authenticated;
grant all on table public.announcements to service_role;

alter table public.ministries enable row level security;
revoke all on table public.ministries from public, anon, authenticated;
grant select on table public.ministries to anon, authenticated;
grant insert, update, delete on table public.ministries to authenticated;
grant all on table public.ministries to service_role;

alter table public.app_content enable row level security;
revoke all on table public.app_content from public, anon, authenticated;
grant select on table public.app_content to anon, authenticated;
grant insert, update on table public.app_content to authenticated;
grant all on table public.app_content to service_role;

grant usage, select on all sequences in schema public to authenticated;

-- 4. Recreate clean role-scoped RLS policies
-- Profiles
drop policy if exists "profiles_select_own_or_admin" on public.profiles;
create policy "profiles_select_own_or_admin"
    on public.profiles
    for select
    to authenticated
    using ((select auth.uid()) = id or public.is_admin());

drop policy if exists "profiles_update_own_non_role" on public.profiles;
create policy "profiles_update_own_non_role"
    on public.profiles
    for update
    to authenticated
    using ((select auth.uid()) = id)
    with check (
        (select auth.uid()) = id
        and role = public.current_user_role()
    );

-- Programs
drop policy if exists "programs_select_published_or_admin" on public.programs;
create policy "programs_select_published_or_admin"
    on public.programs
    for select
    to anon, authenticated
    using (status = 'published' or public.is_admin());

drop policy if exists "programs_insert_admin" on public.programs;
create policy "programs_insert_admin"
    on public.programs
    for insert
    to authenticated
    with check (public.is_admin());

drop policy if exists "programs_update_admin" on public.programs;
create policy "programs_update_admin"
    on public.programs
    for update
    to authenticated
    using (public.is_admin())
    with check (public.is_admin());

drop policy if exists "programs_delete_admin" on public.programs;
create policy "programs_delete_admin"
    on public.programs
    for delete
    to authenticated
    using (public.is_admin());

-- Announcements
drop policy if exists "announcements_select_published_or_admin" on public.announcements;
create policy "announcements_select_published_or_admin"
    on public.announcements
    for select
    to anon, authenticated
    using (
        (is_published = true and (expires_at is null or expires_at > now()))
        or public.is_admin()
    );

drop policy if exists "announcements_insert_admin" on public.announcements;
create policy "announcements_insert_admin"
    on public.announcements
    for insert
    to authenticated
    with check (public.is_admin());

drop policy if exists "announcements_update_admin" on public.announcements;
create policy "announcements_update_admin"
    on public.announcements
    for update
    to authenticated
    using (public.is_admin())
    with check (public.is_admin());

drop policy if exists "announcements_delete_admin" on public.announcements;
create policy "announcements_delete_admin"
    on public.announcements
    for delete
    to authenticated
    using (public.is_admin());

-- Ministries
drop policy if exists "ministries_select_active_or_admin" on public.ministries;
create policy "ministries_select_active_or_admin"
    on public.ministries
    for select
    to anon, authenticated
    using (is_active = true or public.is_admin());

drop policy if exists "ministries_insert_admin" on public.ministries;
create policy "ministries_insert_admin"
    on public.ministries
    for insert
    to authenticated
    with check (public.is_admin());

drop policy if exists "ministries_update_admin" on public.ministries;
create policy "ministries_update_admin"
    on public.ministries
    for update
    to authenticated
    using (public.is_admin())
    with check (public.is_admin());

drop policy if exists "ministries_delete_admin" on public.ministries;
create policy "ministries_delete_admin"
    on public.ministries
    for delete
    to authenticated
    using (public.is_admin());

-- App Content
drop policy if exists "app_content_select_public" on public.app_content;
create policy "app_content_select_public"
    on public.app_content
    for select
    to anon, authenticated
    using (true);

drop policy if exists "app_content_insert_admin" on public.app_content;
create policy "app_content_insert_admin"
    on public.app_content
    for insert
    to authenticated
    with check (public.is_admin());

drop policy if exists "app_content_update_admin" on public.app_content;
create policy "app_content_update_admin"
    on public.app_content
    for update
    to authenticated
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

-- Reload PostgREST schema cache immediately
notify pgrst, 'reload schema';

-- Optional: uncomment and replace with your admin email to promote your account:
-- update public.profiles set role = 'admin' where lower(email) = lower('your-admin-email@example.com');
