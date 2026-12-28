-- New installations without demo data get the schema only.
alter table movies add column released_on date,
                   add column backdrop text,
                   add column sample_screen smallint unique check (sample_screen between 1 and 12),
                   add column archived boolean not null default false;
create table demo_editions (edition date primary key);
