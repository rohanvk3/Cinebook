-- A managed identity never claims an existing password, owner or staff account.
alter table users add column neon_subject uuid unique;

-- Exchange each upstream sign-in only once, including after local sign-out.
create table managed_sign_ins (
  provider_session uuid primary key,
  expires timestamptz not null
);
create index managed_sign_ins_expiry on managed_sign_ins(expires);
