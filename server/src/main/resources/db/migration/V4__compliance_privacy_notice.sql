CREATE TABLE compliance_privacy_notice (
    notice_id text NOT NULL CHECK (btrim(notice_id) <> ''),
    notice_version text NOT NULL CHECK (btrim(notice_version) <> ''),
    purpose text NOT NULL CHECK (purpose IN ('COMPANY_ONBOARDING','STUDENT_ONBOARDING')),
    jurisdiction text NOT NULL CHECK (btrim(jurisdiction) <> ''),
    scope text NOT NULL CHECK (scope IN ('LOCAL_TEST','OPERATIONAL')),
    status text NOT NULL CHECK (status IN ('APPROVED','TEST_ONLY','SUSPENDED','SUPERSEDED')),
    content_sha256 char(64) NOT NULL CHECK (content_sha256 ~ '^[0-9a-f]{64}$'),
    content_format text NOT NULL CHECK (content_format = 'company-onboarding-notice-json-v1'),
    valid_from timestamptz NOT NULL,
    valid_until timestamptz NOT NULL CHECK (valid_until > valid_from),
    row_version bigint NOT NULL DEFAULT 0 CHECK (row_version >= 0),
    PRIMARY KEY (notice_id, notice_version),
    CHECK ((status <> 'TEST_ONLY' OR scope = 'LOCAL_TEST') AND (status <> 'APPROVED' OR scope = 'OPERATIONAL'))
);
CREATE INDEX compliance_notice_applicability_idx
    ON compliance_privacy_notice (purpose, jurisdiction, scope, status, valid_from);
CREATE TABLE compliance_privacy_notice_text (
    notice_id text NOT NULL,
    notice_version text NOT NULL,
    locale text NOT NULL CHECK (btrim(locale) <> ''),
    body_utf8 bytea NOT NULL CHECK (octet_length(body_utf8) > 0),
    PRIMARY KEY (notice_id, notice_version, locale),
    FOREIGN KEY (notice_id, notice_version) REFERENCES compliance_privacy_notice ON DELETE RESTRICT
);
