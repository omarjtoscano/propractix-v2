-- Only organization owns these tables. Pending submissions never reserve a fiscal identity.
CREATE TABLE organization_tax_key_set (
    singleton_id smallint PRIMARY KEY CHECK (singleton_id = 1),
    epoch bigint NOT NULL CHECK (epoch > 0),
    active_versions text[] NOT NULL CHECK (cardinality(active_versions) > 0 AND array_ndims(active_versions) = 1
        AND array_position(active_versions, NULL) IS NULL),
    updated_at timestamptz NOT NULL
);

CREATE TABLE organization_company (
    tenant_id uuid PRIMARY KEY CHECK (tenant_id::text ~ '^.{14}4...-[89ab]'),
    legal_name_encrypted bytea NOT NULL CHECK (octet_length(legal_name_encrypted) >= 32),
    trade_name_encrypted bytea CHECK (octet_length(trade_name_encrypted) >= 32),
    registered_country text NOT NULL CHECK (registered_country ~ '^[A-Z]{2}$'),
    tax_identifier_type text NOT NULL CHECK (tax_identifier_type ~ '^[A-Z][A-Z0-9_]*$'),
    tax_identifier_encrypted bytea NOT NULL CHECK (octet_length(tax_identifier_encrypted) >= 32),
    preferred_locale text CHECK (btrim(preferred_locale) <> ''),
    initial_locale text NOT NULL CHECK (btrim(initial_locale) <> ''),
    time_zone text NOT NULL CHECK (btrim(time_zone) <> ''),
    status text NOT NULL CHECK (status = 'SELF_DECLARED'),
    created_at timestamptz NOT NULL,
    row_version bigint NOT NULL DEFAULT 0 CHECK (row_version >= 0),
    UNIQUE (tenant_id, registered_country, tax_identifier_type)
);

CREATE TABLE organization_company_onboarding (
    onboarding_id uuid PRIMARY KEY CHECK (onboarding_id::text ~ '^.{14}4...-[89ab]'),
    operation_id uuid NOT NULL UNIQUE CHECK (operation_id <> onboarding_id AND operation_id::text ~ '^.{14}4...-[89ab]'),
    tenant_id uuid REFERENCES organization_company ON DELETE RESTRICT,
    legal_name_encrypted bytea CHECK (octet_length(legal_name_encrypted) >= 32),
    trade_name_encrypted bytea CHECK (octet_length(trade_name_encrypted) >= 32),
    tax_identifier_encrypted bytea CHECK (octet_length(tax_identifier_encrypted) >= 32),
    administrator_name_encrypted bytea CHECK (octet_length(administrator_name_encrypted) >= 32),
    administrator_email_encrypted bytea CHECK (octet_length(administrator_email_encrypted) >= 32),
    registered_country text NOT NULL CHECK (registered_country ~ '^[A-Z]{2}$'),
    tax_identifier_type text NOT NULL CHECK (tax_identifier_type ~ '^[A-Z][A-Z0-9_]*$'),
    preferred_locale text CHECK (btrim(preferred_locale) <> ''),
    initial_locale text NOT NULL CHECK (btrim(initial_locale) <> ''),
    time_zone text NOT NULL CHECK (btrim(time_zone) <> ''),
    admission_policy_id text NOT NULL CHECK (btrim(admission_policy_id) <> ''),
    admission_policy_version text NOT NULL CHECK (btrim(admission_policy_version) <> ''),
    status text NOT NULL,
    continuation text NOT NULL CHECK (continuation IN ('AWAIT_IDENTITY', 'COMPANY_REVIEW_REQUIRED')),
    initial_role text NOT NULL CHECK (initial_role = 'COMPANY_OWNER'),
    routing_result text CHECK (routing_result IN ('MAIL_CAPABLE', 'NO_MAIL_ROUTE', 'INDETERMINATE')),
    submitted_at timestamptz NOT NULL,
    expires_at timestamptz NOT NULL CHECK (expires_at > submitted_at),
    last_changed_at timestamptz NOT NULL CHECK (last_changed_at >= submitted_at),
    aggregate_version bigint NOT NULL CHECK (aggregate_version >= 0),
    row_version bigint NOT NULL DEFAULT 0 CHECK (row_version >= 0),
    pii_purged_at timestamptz,
    privacy_notice_id text NOT NULL CHECK (btrim(privacy_notice_id) <> ''),
    privacy_notice_version text NOT NULL CHECK (btrim(privacy_notice_version) <> ''),
    privacy_content_sha256 char(64) NOT NULL CHECK (privacy_content_sha256 ~ '^[0-9a-f]{64}$'),
    privacy_purpose text NOT NULL CHECK (privacy_purpose = 'COMPANY_ONBOARDING'),
    privacy_jurisdiction text NOT NULL CHECK (btrim(privacy_jurisdiction) <> ''),
    privacy_status text NOT NULL,
    privacy_scope text NOT NULL,
    privacy_valid_from timestamptz NOT NULL,
    privacy_valid_until timestamptz NOT NULL,
    privacy_recorded_at timestamptz NOT NULL,
    CHECK (privacy_recorded_at >= privacy_valid_from AND privacy_recorded_at < privacy_valid_until),
    CHECK ((privacy_status, privacy_scope) IN (('TEST_ONLY','LOCAL_TEST'), ('APPROVED','OPERATIONAL'))),
    CHECK ((status IN ('SUBMITTED','IDENTITY_PENDING') AND tenant_id IS NULL)
        OR (status IN ('EMAIL_PENDING','READY') AND tenant_id IS NOT NULL) OR status IN ('FAILED','EXPIRED')),
    CHECK ((pii_purged_at IS NULL AND num_nonnulls(legal_name_encrypted, tax_identifier_encrypted,
            administrator_name_encrypted, administrator_email_encrypted) = 4)
        OR (pii_purged_at IS NOT NULL AND num_nonnulls(legal_name_encrypted, tax_identifier_encrypted,
            administrator_name_encrypted, administrator_email_encrypted, trade_name_encrypted) = 0)),
    UNIQUE (onboarding_id, registered_country, tax_identifier_type)
);
CREATE INDEX organization_onboarding_tenant_idx ON organization_company_onboarding (tenant_id, onboarding_id)
    WHERE tenant_id IS NOT NULL;
CREATE INDEX organization_onboarding_expiry_idx ON organization_company_onboarding (expires_at, onboarding_id)
    WHERE status IN ('SUBMITTED','IDENTITY_PENDING','EMAIL_PENDING') AND pii_purged_at IS NULL;
CREATE INDEX organization_onboarding_purge_idx ON organization_company_onboarding (pii_purged_at, onboarding_id);

CREATE TABLE organization_company_tax_fingerprint (
    company_id uuid NOT NULL,
    registered_country text NOT NULL,
    tax_identifier_type text NOT NULL,
    key_version text NOT NULL CHECK (btrim(key_version) <> ''),
    fingerprint bytea NOT NULL CHECK (octet_length(fingerprint) = 32),
    created_at timestamptz NOT NULL,
    PRIMARY KEY (company_id, key_version),
    FOREIGN KEY (company_id, registered_country, tax_identifier_type)
        REFERENCES organization_company (tenant_id, registered_country, tax_identifier_type) ON DELETE CASCADE,
    CONSTRAINT uq_company_tax_identity UNIQUE (registered_country, tax_identifier_type, key_version, fingerprint)
);

CREATE TABLE organization_company_onboarding_tax_fingerprint (
    onboarding_id uuid NOT NULL,
    registered_country text NOT NULL,
    tax_identifier_type text NOT NULL,
    key_version text NOT NULL CHECK (btrim(key_version) <> ''),
    fingerprint bytea NOT NULL CHECK (octet_length(fingerprint) = 32),
    created_at timestamptz NOT NULL,
    PRIMARY KEY (onboarding_id, key_version),
    FOREIGN KEY (onboarding_id, registered_country, tax_identifier_type)
        REFERENCES organization_company_onboarding (onboarding_id, registered_country, tax_identifier_type) ON DELETE CASCADE
);
