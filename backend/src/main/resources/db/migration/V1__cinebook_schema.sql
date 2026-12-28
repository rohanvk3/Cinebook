create table if not exists users (
 id serial primary key, email varchar(254) unique not null, name varchar(100) not null,
 password text, google_id text unique, role text not null default 'CUSTOMER' check(role in ('CUSTOMER','ADMIN'))
);
create table if not exists movies(
 id serial primary key, title text unique not null, genre text not null, language text not null,
 minutes int not null check(minutes between 1 and 240), story text not null, art int not null,
 certificate text not null default 'UA 13+', director text not null default '', actors text not null default '',
 poster text, seed_score numeric(3,1) default 0, votes int default 0
);
create table if not exists theatres(
 id serial primary key, name text unique not null, city text not null, address text default ''
);
create table if not exists shows(
 id serial primary key, movie int references movies not null, theatre int references theatres not null,
 screen int not null check(screen between 1 and 50), starts timestamptz not null, price int not null check(price between 1 and 10000),
 format text not null default '2D', unique(theatre,screen,starts)
);
create index if not exists shows_by_movie on shows(movie,starts);
create table if not exists reservations(
 id uuid primary key, customer int references users not null, showing int references shows not null,
 expires timestamptz not null, confirmed timestamptz, cancelled timestamptz, admitted timestamptz,
 labels text not null, subtotal int not null, fee int not null, combo int not null default 0,
 discount int not null default 0, total int generated always as (subtotal+fee+combo*220-discount) stored,
 unique(id,showing), check (cancelled is null or (confirmed is not null and admitted is null))
);
create table if not exists seats(
 showing int not null, label text not null, reservation uuid not null,
 foreign key(reservation,showing) references reservations(id,showing) on delete cascade,
 primary key(showing,label)
);
create index if not exists seats_by_reservation on seats(reservation);
create index if not exists reservations_by_customer on reservations(customer);
create index if not exists reservations_by_show on reservations(showing);
create table if not exists saved(
 customer int references users, movie int references movies, primary key(customer,movie)
);
create table if not exists reviews(
 customer int references users, movie int references movies, score int not null check(score between 1 and 10),
 body text not null, posted timestamptz default now(), primary key(customer,movie)
);
create table if not exists demo_days(day date primary key);
alter table reservations add column if not exists snacks text not null default '{}';
alter table reservations add column if not exists food_extra int not null default 0;
alter table reservations add column if not exists gateway_order text unique;
alter table reservations add column if not exists payment_ref text unique;
alter table reservations add column if not exists delivery text;

-- Seat labels are positions in a snapshot. A zero represents a blocked seat.
create table if not exists screen_maps(
 theatre int references theatres on delete cascade, screen int check(screen between 1 and 50),
 layout text not null, capacity int not null, primary key(theatre,screen)
);
alter table shows add column if not exists layout text not null default '1111111111/1111111111/1111111111/1111111111/1111111111/1111111111/1111111111/1111111111';
alter table shows add column if not exists capacity int not null default 80;
create table if not exists stock(
 theatre int references theatres on delete cascade, item text, price int not null, units int not null default 50, active boolean not null default true,
 primary key(theatre,item), check(price between 1 and 5000 and units>=0)
);
create table if not exists food_lines(
 booking uuid references reservations on delete cascade,item text, theatre int not null, quantity int not null, price int not null,
 primary key(booking,item),foreign key(theatre,item) references stock
);
create index if not exists food_by_site on food_lines(theatre,item);

alter table users add column if not exists token_version integer not null default 0;
create table if not exists email_codes(
 account int references users on delete cascade, purpose text, digest text not null,
 issued timestamptz not null default now(), tries int not null default 0,
 primary key(account,purpose)
);
create table if not exists code_limits(
 source text primary key, since timestamptz default now(), requests int default 1
);

alter table movies add column if not exists tmdb_id int unique;
alter table movies add column if not exists trailer text;

-- Orders survive released and expired holds so a late capture can be returned.
create table if not exists payment_orders(
 order_id text primary key, booking uuid not null, payer int not null, showing int not null,
 paise int not null check(paise>0), state text default 'OPEN',
 next_at timestamptz default now()+interval '30 seconds', created timestamptz default now()
);
create index if not exists lookup_payments on payment_orders(next_at) where state in ('OPEN','FAILED','RETRY');
create table if not exists refunds(
 id uuid primary key, booking uuid not null, payer int not null, payment text unique not null,
 paise int not null check(paise>0), reason text not null, state text not null,
 provider_id text unique, attempts int not null default 0, next_at timestamptz default now(),created timestamptz default now()
);
alter table reservations add column if not exists payment_failed boolean not null default false;

-- Ticket mail is queued inside the booking transaction and sent after commit.
alter table reservations add column if not exists mail_attempts integer not null default 0;
alter table reservations add column if not exists mail_attempt_at timestamptz;
create index if not exists pending_ticket_mail on reservations(confirmed) where delivery='Queued' and cancelled is null;

-- Keep webhook receipts and notification jobs separate from customer data.
create table if not exists gateway_events(
 event_id text primary key, kind text not null, received timestamptz not null default now()
);
create table if not exists mail_jobs(
 id bigserial primary key, refund uuid not null references refunds(id),
 kind text not null, attempts int not null default 0, next_at timestamptz default now(),
 sent timestamptz, unique(refund,kind)
);
create index if not exists pending_notice on mail_jobs(next_at) where sent is null and attempts<4;
create index if not exists reporting_dates on reservations(confirmed) where confirmed is not null;

create table if not exists tmdb_sync(
 id integer primary key check(id=1), enabled boolean default false,
 last_run timestamptz, summary text, requested boolean default false
);
insert into tmdb_sync(id) values(1) on conflict do nothing;

-- V7: an owner operates exactly one cinema. Admins keep platform-wide access.
alter table users add column if not exists owner_theatre integer references theatres(id);
alter table users drop constraint if exists users_role_check;
alter table users add constraint users_role_check check (
  (role in ('CUSTOMER','ADMIN') and owner_theatre is null)
  or (role='OWNER' and owner_theatre is not null)
);
alter table movies add column if not exists portraits text default '{}';
alter table reservations add column if not exists offer_code text;
update reservations set offer_code='CINE10' where discount>0 and offer_code is null;
create table if not exists favourites (
 customer int references users on delete cascade,
 theatre int references theatres on delete cascade,
 primary key(customer,theatre)
);
