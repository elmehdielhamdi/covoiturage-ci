alter table ride_request
    add column if not exists meeting_point_latitude double precision,
    add column if not exists meeting_point_longitude double precision,
    add column if not exists current_location_latitude double precision,
    add column if not exists current_location_longitude double precision,
    add column if not exists destination_latitude double precision,
    add column if not exists destination_longitude double precision;
