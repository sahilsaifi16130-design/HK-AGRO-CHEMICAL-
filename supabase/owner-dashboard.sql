-- H.K AGRO CHEMICAL secure owner dashboard (Supabase)
create table if not exists public.hk_admins(user_id uuid primary key references auth.users(id) on delete cascade, created_at timestamptz not null default now());
create table if not exists public.farmer_registrations(id bigint generated always as identity primary key,name text not null check(char_length(name) between 2 and 80),mobile text not null check(mobile ~ '^[0-9+ -]{10,16}$'),city text not null,state text not null,consent boolean not null check(consent=true),source text not null default 'website',created_at timestamptz not null default now());
create table if not exists public.hk_usage_events(id bigint generated always as identity primary key,registration_id bigint references public.farmer_registrations(id) on delete set null,event_name text not null check(char_length(event_name) between 1 and 60),page text not null default 'website',consent boolean not null check(consent=true),created_at timestamptz not null default now());
alter table public.hk_admins enable row level security;
alter table public.farmer_registrations enable row level security;
alter table public.hk_usage_events enable row level security;
drop policy if exists "owner sees own admin record" on public.hk_admins;
create policy "owner sees own admin record" on public.hk_admins for select to authenticated using(user_id=auth.uid());
drop policy if exists "farmer consented registration" on public.farmer_registrations;
create policy "farmer consented registration" on public.farmer_registrations for insert to anon,authenticated with check(consent=true);
drop policy if exists "owner reads farmer registrations" on public.farmer_registrations;
create policy "owner reads farmer registrations" on public.farmer_registrations for select to authenticated using(exists(select 1 from public.hk_admins a where a.user_id=auth.uid()));
drop policy if exists "owner updates farmer registrations" on public.farmer_registrations;
create policy "owner updates farmer registrations" on public.farmer_registrations for update to authenticated using(exists(select 1 from public.hk_admins a where a.user_id=auth.uid())) with check(exists(select 1 from public.hk_admins a where a.user_id=auth.uid()));
drop policy if exists "consented usage event insert" on public.hk_usage_events;
create policy "consented usage event insert" on public.hk_usage_events for insert to anon,authenticated with check(consent=true);
drop policy if exists "owner reads usage events" on public.hk_usage_events;
create policy "owner reads usage events" on public.hk_usage_events for select to authenticated using(exists(select 1 from public.hk_admins a where a.user_id=auth.uid()));
create index if not exists farmer_registrations_created_idx on public.farmer_registrations(created_at desc);
create index if not exists hk_usage_events_created_idx on public.hk_usage_events(created_at desc);
-- After creating your own login in Supabase Authentication > Users, run:
-- insert into public.hk_admins(user_id) values ('PASTE_YOUR_AUTH_USER_UID_HERE');
