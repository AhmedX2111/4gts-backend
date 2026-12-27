-- PostgreSQL schema & seed script for Mobile Number Portability (MNP)

CREATE TABLE IF NOT EXISTS operators (
    id               BIGSERIAL PRIMARY KEY,
    name             VARCHAR(50) NOT NULL UNIQUE,
    organization_key VARCHAR(50) NOT NULL UNIQUE,
    range_start      VARCHAR(11) NOT NULL,
    range_end        VARCHAR(11) NOT NULL
);

CREATE TABLE IF NOT EXISTS porting_requests (
    id                    BIGSERIAL PRIMARY KEY,
    phone_number          VARCHAR(11) NOT NULL,
    recipient_operator_id BIGINT      NOT NULL REFERENCES operators (id),
    donor_operator_id     BIGINT      NOT NULL REFERENCES operators (id),
    status                VARCHAR(20) NOT NULL,
    created_at            TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at            TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    resolved_at           TIMESTAMPTZ
);

CREATE INDEX IF NOT EXISTS idx_porting_requests_status_created_at
    ON porting_requests (status, created_at);

CREATE UNIQUE INDEX IF NOT EXISTS uq_porting_requests_pending_phone
    ON porting_requests (phone_number)
    WHERE status = 'PENDING';

CREATE TABLE IF NOT EXISTS ported_numbers (
    id                   BIGSERIAL PRIMARY KEY,
    phone_number         VARCHAR(11) NOT NULL UNIQUE,
    original_operator_id BIGINT      NOT NULL REFERENCES operators (id),
    current_operator_id  BIGINT      NOT NULL REFERENCES operators (id),
    ported_at            TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at           TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

INSERT INTO operators (name, organization_key, range_start, range_end)
VALUES
    ('Vodafone', 'vodafone', '01000000000', '01099999999'),
    ('Etisalat', 'etisalat', '01100000000', '01199999999'),
    ('Orange',   'orange',   '01200000000', '01299999999')
ON CONFLICT (organization_key) DO NOTHING;
