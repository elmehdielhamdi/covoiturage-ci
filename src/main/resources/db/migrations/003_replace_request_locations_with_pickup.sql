alter table ride_request
    add column if not exists pickup_location varchar(255),
    add column if not exists pickup_latitude double precision,
    add column if not exists pickup_longitude double precision;

do $$
begin
    if exists (
        select 1 from information_schema.columns
        where table_name = 'ride_request' and column_name = 'current_location'
    ) then
        update ride_request
        set pickup_location = coalesce(nullif(current_location, ''), pickup_location),
            pickup_latitude = coalesce(current_location_latitude, pickup_latitude),
            pickup_longitude = coalesce(current_location_longitude, pickup_longitude)
        where pickup_location is null;
    end if;

    if exists (
        select 1 from information_schema.columns
        where table_name = 'ride_request' and column_name = 'meeting_point'
    ) then
        update ride_request
        set pickup_location = coalesce(pickup_location, nullif(meeting_point, '')),
            pickup_latitude = coalesce(pickup_latitude, meeting_point_latitude),
            pickup_longitude = coalesce(pickup_longitude, meeting_point_longitude)
        where pickup_location is null;
    end if;
end $$;

alter table ride_request
    alter column pickup_location set not null;

alter table ride_request
    drop column if exists meeting_point,
    drop column if exists meeting_point_latitude,
    drop column if exists meeting_point_longitude,
    drop column if exists current_location,
    drop column if exists current_location_latitude,
    drop column if exists current_location_longitude;
