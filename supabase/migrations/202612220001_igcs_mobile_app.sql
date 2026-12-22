create table if not exists public.igcs_children (
 id uuid primary key default gen_random_uuid(),
 parent_id uuid not null references auth.users(id) on delete cascade,
 child_name text not null check (char_length(child_name) between 1 and 120),
 age smallint not null check (age between 2 and 19),
 created_at timestamptz not null default now()
);
alter table public.igcs_children enable row level security;
revoke all on public.igcs_children from anon;
grant select,insert,update,delete on public.igcs_children to authenticated;
drop policy if exists "Parents manage own learner profiles" on public.igcs_children;
create policy "Parents manage own learner profiles" on public.igcs_children for all to authenticated using (parent_id=auth.uid()) with check (parent_id=auth.uid());