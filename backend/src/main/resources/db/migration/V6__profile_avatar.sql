-- Existing accounts continue to use their initials until an avatar is chosen.
alter table users add column avatar varchar(65536);
