CREATE TABLE IF NOT EXISTS user_account (
    id              BIGSERIAL PRIMARY KEY,
    first_name      VARCHAR(100) NOT NULL,
    last_name       VARCHAR(100) NOT NULL,
    email           VARCHAR(255) NOT NULL UNIQUE,
    password_hash   VARCHAR(60)  NOT NULL,
    available_seats INTEGER      NOT NULL DEFAULT 0,
    created_at      TIMESTAMP    NOT NULL,
    CONSTRAINT ck_user_account_available_seats CHECK (available_seats BETWEEN 0 AND 8)
);

CREATE TABLE IF NOT EXISTS ride_request (
    id                    BIGSERIAL PRIMARY KEY,
    passenger_id          BIGINT           NOT NULL REFERENCES user_account(id) ON DELETE CASCADE,
    pickup_location       VARCHAR(255)     NOT NULL,
    pickup_latitude       DOUBLE PRECISION,
    pickup_longitude      DOUBLE PRECISION,
    destination           VARCHAR(255)     NOT NULL,
    destination_latitude  DOUBLE PRECISION,
    destination_longitude DOUBLE PRECISION,
    requested_seats       INTEGER          NOT NULL,
    created_at            TIMESTAMP        NOT NULL,
    status                VARCHAR(32)      NOT NULL,
    CONSTRAINT ck_ride_request_requested_seats CHECK (requested_seats BETWEEN 1 AND 8),
    CONSTRAINT ck_ride_request_status CHECK (status IN ('PENDING', 'CANCELLED', 'ACCEPTED'))
);

CREATE INDEX IF NOT EXISTS idx_ride_request_passenger_status
    ON ride_request (passenger_id, status);

CREATE INDEX IF NOT EXISTS idx_ride_request_status_created
    ON ride_request (status, created_at DESC);

CREATE TABLE IF NOT EXISTS request_refusal (
    id              BIGSERIAL PRIMARY KEY,
    ride_request_id BIGINT    NOT NULL REFERENCES ride_request(id) ON DELETE CASCADE,
    driver_id       BIGINT    NOT NULL REFERENCES user_account(id) ON DELETE CASCADE,
    created_at      TIMESTAMP NOT NULL,
    CONSTRAINT uk_request_refusal_request_driver UNIQUE (ride_request_id, driver_id)
);

CREATE TABLE IF NOT EXISTS trip (
    id              BIGSERIAL PRIMARY KEY,
    ride_request_id BIGINT      NOT NULL REFERENCES ride_request(id) ON DELETE CASCADE,
    driver_id       BIGINT      NOT NULL REFERENCES user_account(id) ON DELETE CASCADE,
    passenger_id    BIGINT      NOT NULL REFERENCES user_account(id) ON DELETE CASCADE,
    status          VARCHAR(32) NOT NULL,
    created_at      TIMESTAMP   NOT NULL,
    CONSTRAINT uk_trip_ride_request UNIQUE (ride_request_id),
    CONSTRAINT ck_trip_status CHECK (status IN ('IN_PROGRESS', 'COMPLETED'))
);

CREATE INDEX IF NOT EXISTS idx_trip_driver_status
    ON trip (driver_id, status);

CREATE INDEX IF NOT EXISTS idx_trip_passenger_status
    ON trip (passenger_id, status);

CREATE TABLE IF NOT EXISTS rating (
    id            BIGSERIAL PRIMARY KEY,
    trip_id       BIGINT        NOT NULL REFERENCES trip(id) ON DELETE CASCADE,
    rater_id      BIGINT        NOT NULL REFERENCES user_account(id) ON DELETE CASCADE,
    rated_user_id BIGINT        NOT NULL REFERENCES user_account(id) ON DELETE CASCADE,
    score         INTEGER       NOT NULL,
    comment       VARCHAR(1000),
    created_at    TIMESTAMP     NOT NULL,
    CONSTRAINT uk_rating_trip_rater UNIQUE (trip_id, rater_id),
    CONSTRAINT ck_rating_score CHECK (score BETWEEN 1 AND 5)
);
