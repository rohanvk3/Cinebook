create index booking_history on reservations(customer,expires desc,id desc);
create index cinema_schedule on shows(theatre,starts,id);
create index future_shows on shows(starts,id);
create index review_history on reviews(movie,posted desc);

-- A shared, transactionally updated cache namespace. Rollback leaves the old key intact.
create table catalog_revision (
  singleton boolean primary key default true check(singleton),
  revision uuid not null default gen_random_uuid()
);
insert into catalog_revision default values;
create function bump_catalog_revision() returns trigger language plpgsql as $body$
begin
  update catalog_revision set revision = gen_random_uuid();
  return null;
end;
$body$;
create trigger catalog_films after insert or update or delete or truncate on movies
  for each statement execute function bump_catalog_revision();
create trigger catalog_venues after insert or update or delete or truncate on theatres
  for each statement execute function bump_catalog_revision();
create trigger catalog_times after insert or update or delete or truncate on shows
  for each statement execute function bump_catalog_revision();
create trigger catalog_ratings after insert or update or delete or truncate on reviews
  for each statement execute function bump_catalog_revision();
