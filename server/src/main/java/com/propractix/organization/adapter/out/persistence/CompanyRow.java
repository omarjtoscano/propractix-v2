package com.propractix.organization.adapter.out.persistence;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "organization_company")
class CompanyRow extends AdmittedProfileRow {
    @Id UUID tenantId;
    Instant createdAt;
    @Override FiscalIndex.Owner owner() { return FiscalIndex.Owner.COMPANY; }
    @Override UUID id() { return tenantId; }
}
