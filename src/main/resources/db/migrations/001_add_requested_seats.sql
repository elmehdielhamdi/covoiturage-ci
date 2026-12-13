alter table ride_request
    add column if not exists requested_seats integer;

update ride_request
set requested_seats = 1
where requested_seats is null;

alter table ride_request
    alter column requested_seats set not null;

do $$
begin
    if not exists (
        select 1
        from pg_constraint
        where conname = 'ck_ride_request_requested_seats'
    ) then
        alter table ride_request
            add constraint ck_ride_request_requested_seats
            check (requested_seats between 1 and 8);
    end if;
end
$$;
