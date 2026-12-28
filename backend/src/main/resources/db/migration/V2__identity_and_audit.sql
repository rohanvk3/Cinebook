alter table users add column verified_at timestamptz;
update users set verified_at = now() where google_id is not null;

-- Registration is separate from sign-in/reset. No user exists until proof of email.
create table signup_codes (
  email varchar(254) primary key,
  digest text not null,
  issued timestamptz not null default clock_timestamp(),
  tries int not null default 0
);

create table login_sessions (
  id uuid primary key,
  account int not null references users on delete cascade,
  token_version integer not null,
  secret_hash bytea not null,
  created_at timestamptz not null default now(),
  expires timestamptz not null default now()+interval '7 days',
  last_used timestamptz not null default now()
);
create index login_sessions_by_user on login_sessions(account);
create index login_sessions_expiry on login_sessions(expires);
create index signup_codes_expiry on signup_codes(issued);

create table api_windows (
  client_key text not null,
  bucket text not null,
  window_start timestamptz not null,
  hits integer not null,
  primary key(client_key,bucket)
);
create index api_window_expiry on api_windows(window_start);

create table audit_events (
  id bigserial primary key,
  occurred timestamptz not null default clock_timestamp(),
  request_id uuid not null,
  actor integer,
  event varchar(80) not null,
  method varchar(12) not null,
  route varchar(250) not null,
  status integer not null
);
create index audit_by_time on audit_events(occurred);
create index audit_by_actor on audit_events(actor,id desc);
