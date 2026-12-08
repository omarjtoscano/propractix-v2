# Plan técnico propuesto — Incremento 1

- El Product Owner acepta I1-H03 E3 el 2026-12-08 sobre `e3ac8f47dd3af7c5ed79985d173403d71395f2c9` y confirma CI, Trivy y Build OCI en verde para ese SHA funcional. E1, E2 y E3 `ACCEPTED`. H03 `IN_PROGRESS`. E4 y posteriores `NOT_AUTHORIZED / NOT_STARTED`. `CL0_CLOUD_STAGING` sigue `PENDING`. Autoriza el registro documental y la actualización de la misma Draft PR #27. El PO verificará los checks del commit documental antes de fusionar. [Evidencia E3](../reviews/i1-h03-e3-persistence-evidence.md).

- Registro histórico de implementación. El PO confirma el 2026-12-07 la autorización local del 2026-12-04 para la implementación de I1-H03 E3 desde `c8ae00a9a593e4d35bdd4c23246409b3f694883f` en `feature/i1-h03-e3-company-persistence`. E1/E2 `ACCEPTED`, H03/E3 `IN_PROGRESS`, E4 y posteriores `NOT_AUTHORIZED / NOT_STARTED`. Se autoriza la fixture aprobada exclusivamente en pruebas locales, validación PostgreSQL 16, commit, push y Draft PR al incremento. B0/P0/E0 y entrada S0 de H03 pendientes, CL0 `PENDING`. El PO verificará CI, Trivy y Build OCI.

- Estado: Aprobado — revisión 7
- Fecha: 2026-09-15
- Rama: `increment/01-company-identity-catalog`
- Resultado: empresa y estudiante con cuentas verificadas, catálogo universitario consultable, declaración académica trazable y aislamiento tenant demostrado.
- Reemplaza: revisión 6 aprobada en `docs/reviews/resolucion-cloud-staging-revision-6.md`.

**Registro histórico de autorización (2026-11-02, anterior a la aceptación E1):** H02 integrada y
`DONE / ACCEPTED` mediante `f387f260acc0b32ed8a85373cf12d45476371ebe` (PR #19), con
aceptación funcional sobre `9c3c6cdb3ad44fb4b289208f073a1f76694cbf84` y [evidencia conservada](../reviews/aceptacion-i1-h02.md).
El [plan H03](i1-h03-execution-plan.md) está `APPROVED` sobre `27b404c56b0d918e69c20b0319c6cc29daa92b89`
e integrado por PR #21 / `b398694bf1a68b65c674efa579b9c468a207c464`; sus restricciones
históricas de Draft/sin merge quedan sustituidas. El PO aprueba las [decisiones de entrada local E1](i1-h03-execution-plan.md#31-decisiones-de-entrada-de-e1--decisiones-locales-aprobadas)
sobre `b097d0aced1764e88149fa618e598d8891c6b6cf`: contrato de correo/IDNA, política tipada, `P7D` para pruebas E1,
condiciones sintéticas y validación local S0 sin habilitar H03 ni alterar cuotas H02.
La autorización documental histórica permitía registrar aprobación, actualizar [ADR-001, revisión 5](../adr/ADR-001-monolito-modular.md#normalización-técnica-de-correo-e-idna),
referencias y cuerpo de la misma Draft PR #22, validar enlaces/diff y commit/push.
El PO confirma su integración mediante `2e797ebfd5c22481ec0a21f4c0ca8d9933fffbbd` y autoriza
exclusivamente E1 local: dominio Java puro y pruebas sintéticas, documentación, commit/push y Draft PR
al incremento desde `feature/i1-h03-e1-company-domain`. H03/E1 `IN_PROGRESS`, sin aceptación;
E2 y posteriores `NOT_AUTHORIZED / NOT_STARTED`. Sin dependencia en `pom.xml` ni normalizador técnico;
la conformidad Unicode/ICU se ejecutará en la entrega autorizada del adapter, no en fixtures E1.
B0/P0/E0/entrada S0 de H03 siguen pendientes; concreción ADR-003/007 pendiente antes de E5,
CL0 `PENDING`. Sin políticas publicadas, cambios funcionales H02, merge ni AWS.
Checks a cargo del PO sin espera/supervisión del agente. Se conserva la revisión 7 del plan;
las condiciones históricas de E9 permanecen en los registros siguientes.

**Aceptación histórica de I1-H03 E1 (PO, 2026-11-07, anterior a su integración y a E2):** E1 `ACCEPTED` por aprobación expresa del Product Owner el 2026-11-07 sobre `58c5a047708a5380ea6b8cecbbfc8c133b9f88d6`; H03 sigue `IN_PROGRESS` y E2/posteriores `NOT_AUTHORIZED / NOT_STARTED`. La revisión técnica asistida por Codex en este chat (2026-11-07) y la regresión del locale son distintas de la aprobación del PO. CI, Trivy y Build OCI en verde sobre `58c5a047708a5380ea6b8cecbbfc8c133b9f88d6` según confirmación expresa del PO; no se atribuye esa comprobación al agente. Las suites locales anteriores (`server:test` y `server:verify`: 413 pruebas, 0 fallos, 0 errores y 1 benchmark omitido; 94 casos de dominio) se ejecutaron en un workspace que incluía dos ajustes de imports del PO en pruebas H02 fuera del commit/PR. Se conservan esos ajustes fuera de la PR. Los checks del nuevo SHA documental los verificará e informará el PO, sin espera ni supervisión del agente. Solo se autoriza registrar la aceptación documental y actualizar el cuerpo de la misma Draft PR #23, con commit y push en `feature/i1-h03-e1-company-domain`. Sin código, nuevas suites funcionales, E2, merge ni cambios de gates. B0/P0/E0 y entrada S0 de H03 pendientes; S0 cerrado solo para H02, CL0 `PENDING`, sin AWS.

**Autorización histórica de implementación E2 del Product Owner (2026-11-07, sustituida por su aceptación y la autorización documental vigente):** E1 sigue `ACCEPTED` e integrada mediante `e5c8461c124b284762b782f7a51c590e78b5fb6d` (PR #23); limpieza Jackson integrada mediante `7854d2f4bbb2d5d8fc1c21d3408431505c00b510` (PR #24), confirmadas expresamente por el PO. Se autoriza exclusivamente `I1-H03 E2 — Puertos y casos de uso con dobles` conforme al plan aprobado, en `feature/i1-h03-e2-company-onboarding-application`, desde `increment/01-company-identity-catalog` actualizada sobre `7854d2f4bbb2d5d8fc1c21d3408431505c00b510`. H03 y E2 `IN_PROGRESS`, sin aceptación de E2; E3 y posteriores `NOT_AUTHORIZED / NOT_STARTED`. Incluye submit tipado sin HTTP, puertos, aviso autoritativo mediante `ResolveApplicablePrivacyNotice`, contrato público `PrepareAdministratorAccount` sin implementación ni llamada síncrona desde submit, eventos mínimos versionados y pruebas con dobles exclusivamente sintéticos. Autorizados validación local, documentación, commit, push y Draft PR al incremento, sin merge. B0/P0/E0 y entrada S0 de H03 pendientes; S0 cerrado solo para H02, CL0 `PENDING`. Sin SQL/JPA, migraciones, relay, idempotencia durable, DNS real, ICU4J, HTTP/OpenAPI, frontend, credenciales, políticas publicadas ni AWS. La concreción ADR-003/007 sigue pendiente antes de E5. CI, Trivy y Build OCI los verificará e informará el PO, sin espera ni supervisión del agente. Evidencia: [E2](../reviews/i1-h03-e2-application-evidence.md).

**Aceptación E2 y autorización histórica del Product Owner (2026-11-07):** `I1-H03 E2 — Puertos y casos de uso con dobles` queda `ACCEPTED` por aprobación expresa del PO sobre el commit funcional `7bd2fed1d06e9a45a041beeb59bb710018247a06`. H03 sigue `IN_PROGRESS`; E1 sigue `ACCEPTED` e integrada mediante `e5c8461c124b284762b782f7a51c590e78b5fb6d`; limpieza Jackson integrada por `7854d2f4bbb2d5d8fc1c21d3408431505c00b510`. E3 y posteriores `NOT_AUTHORIZED / NOT_STARTED`. Las ejecuciones locales anteriores reportadas de `server:test` y `server:verify` fueron de 466 pruebas cada una, 0 fallos, 0 errores y 1 benchmark omitido; no se ejecutan de nuevo en este cambio documental. La revisión técnica asistida por Codex en este chat (2026-11-07), incluida la corrección de los hallazgos sobre commit incierto y huella autoritativa del aviso, es distinta de la aceptación del PO y de los checks remotos. CI, Trivy y Build OCI en verde sobre ese SHA funcional según confirmación expresa del PO; no se atribuye su comprobación al agente. Solo se autoriza registrar la aceptación en documentación y cuerpo de la misma Draft PR #25, con commit y push exclusivamente documentales en `feature/i1-h03-e2-company-onboarding-application`. Sin código, nuevas suites funcionales, E3, merge, cierre de gates ni AWS. B0/P0/E0 y entrada S0 de H03 pendientes; S0 cerrado solo para H02 y CL0 `PENDING`. La concreción ADR-003/007 continúa pendiente antes de E5. Los checks del nuevo SHA documental los verificará e informará el PO, sin espera ni supervisión del agente. [Evidencia E2](../reviews/i1-h03-e2-application-evidence.md).

## 1. Decisiones de producto incorporadas

1. La empresa es el tenant principal y la universidad no necesita cuenta.
2. Verificar el correo activa la cuenta del administrador, pero la empresa queda `SELF_DECLARED`.
3. La verificación empresarial es independiente y será obligatoria antes de publicar ofertas en el Incremento 2.
4. Una `UserAccount` global puede actuar como estudiante y tener membresías en una o varias empresas.
5. El tenant activo se selecciona entre membresías vigentes y se incluye en un access token nuevo.
6. El catálogo inicial contiene universidades españolas gobernadas; la titulación es una declaración textual, no catálogo canónico.
7. La fundación puede desarrollarse con ML-15 pendiente, pero producción no acepta registros personales sin un aviso aprobado y vigente.
8. Cada historia funcional incluye API, OpenAPI, cliente, UI, español/inglés, seguridad y pruebas que le correspondan.
9. `student` es propietario del perfil y de la declaración académica; I1 registra una declaración no verificada e I3 la reconfirma para la candidatura.
10. H03 no recibe contraseña; H04 verifica el correo y crea la credencial directamente en `identity`.
11. El primer miembro empresarial usa `COMPANY_OWNER`.
12. País empresarial, locale y jurisdicción legal permanecen separados según D-005.
13. Países, locales, correspondencias y fallback proceden de configuración; toda etiqueta visible procede de i18n.
14. La referencia del aviso enviada por el cliente no es autoritativa: el servidor resuelve el aviso vigente y exige coincidencia exacta antes de escribir datos personales.
15. La unicidad fiscal se conserva durante la rotación mediante blind indexes para todas las versiones HMAC activas y un backfill verificable.
16. `DeliverNotification` pertenece a `notifications`; el handler de `VerificationId` pertenece a `identity`; el wiring vive en `configuration` y no crea la dependencia inversa.
17. Crear y verificar el correo del administrador deja la empresa `SELF_DECLARED`; la verificación/aprobación empresarial es un proceso separado del Incremento 2 y bloquea `G1_PUBLICATION`.
18. H03 rechaza dominios de correo público/común mediante `CompanyEmailAdmissionPolicy` versionada; un dominio corporativo propio sigue permitido aunque use Google Workspace o Microsoft 365 como proveedor.
19. La comprobación de ruta de correo es la validación técnica principal después de la política; `NO_MAIL_ROUTE` y un fallo DNS/infraestructura `INDETERMINATE` no rechazan la solicitud, la mantienen pendiente de verificación y activan reintentos.
20. Cada incremento aprobado se despliega en un único entorno AWS `staging`; H01–H05 se aceptan primero en local y el primer despliegue cloud útil verifica el recorrido navegable de H05 según ADR-009.
21. La aceptación local de una historia y su promoción cloud son hitos distintos; `CL0_CLOUD_STAGING` no bloquea cerrar H01 ni avanzar a una sucesora cuyos demás gates estén cerrados.
22. ADR-012 fija PostgreSQL 16, Mailpit y secretos sintéticos mediante archivos/config tree para desarrollo local; LocalStack solo existe en el perfil opcional `aws-contract`. H01–H05 se aceptan sin AWS.

## 2. Gates de preparación

No se inicia implementación no desechable hasta que los ADR aplicables estén en `Aceptado`.

| Gate | Estado | Owners | Bloquea | Resultado requerido |
|---|---|---|---|---|
| `D0_DECISIONS` | `CLOSED` | Producto + Arquitectura + Seguridad | I1-H01 | ADR-001 a ADR-009, ADR-011 y ADR-012 aceptados; ADR-010 reservado; contextos, credencial, roles, duplicados, contratos, correo, desarrollo local y despliegue alineados. |
| `F0_CLIENT_BASELINE` | `CLOSED` | Arquitectura + Frontend | I1-H02 | Versiones exactas, generador OpenAPI, router, i18n, testing, lockfile y política de actualización aprobados. |
| `C0_CATALOG` | `CLOSED` | Producto + Datos | I1-H02 | Alcance aprobado expresamente por el Product Owner el 2026-09-21 sobre el commit `e98e11655da7a8f37b6c26d180d6b7ca2d3e8e52`. |
| `B0_COMPANY_EMAIL_POLICY` | `PENDING` | Producto + Seguridad | I1-H03 | Revisión V1 completada; falta aprobar/publicar la versión inicial, revisar cobertura, ejercitar actualización/rollback y probar política, MX, `INDETERMINATE` y no enumeración. |
| `P0_PRIVACY` | `PENDING` | Producto + Privacidad/Legal + Seguridad | I1-H03 e I1-H06 con datos reales | ML-15, finalidad, campos, evidencia, base jurídica, derechos y retención aprobados. |
| `S0_PUBLIC_ENDPOINTS` | `CLOSED` | Seguridad + Operaciones | I1-H02; cada endpoint público posterior hasta aprobar su propia entrada | [Decisión S0](s0-public-endpoints.md) aprobada expresamente por el Product Owner el 2026-09-27 sobre el commit `fec3b2ed3a5afa04d1c079bda4f2d8981efd5920`: baseline reutilizable y entrada exclusiva de `searchAcademicInstitutions`. |
| `E0_EMAIL` | `PENDING` | Arquitectura + Operaciones + Seguridad + Privacidad/Legal | I1-H04 con correo real | Adapter, remitente/dominio, templates i18n, TTL, métricas, runbook, rol contractual, región, subencargados, retención/borrado, redacción e incident response aprobados. |
| `CL0_CLOUD_STAGING` | `PENDING` | Producto + Arquitectura + Operaciones + Seguridad | Primer despliegue AWS de H05 y releases posteriores | Alcanzar `READY_FOR_APPLICATION` con cuenta, coste, OpenTofu, OIDC, SSM, ECR, secretos y la fixture sintética exclusiva de staging; cerrar solo después de desplegar/verificar H05, rollback y backup/restore. |

Los gates son decisiones/evidencias y no historias de implementación. H01 está `DONE / ACCEPTED` por su aceptación local y no necesita desplegarse en AWS. `C0_CATALOG` está `CLOSED` por aprobación expresa del Product Owner el 2026-09-21 sobre el commit `e98e11655da7a8f37b6c26d180d6b7ca2d3e8e52`. `S0_PUBLIC_ENDPOINTS` está `CLOSED` por aprobación expresa del Product Owner el 2026-09-27 sobre el commit `fec3b2ed3a5afa04d1c079bda4f2d8981efd5920`; tras ese cierre, I1-H02 pasó a `READY`. Actualmente I1-H02 está `DONE / ACCEPTED`; `E1 — Dominio e invariantes` está `ACCEPTED` sobre el commit funcional `ff7567a3bed1cd4465925f983f58fcaf09c7c1f1`; `E2 — Casos de uso y puertos` está `ACCEPTED` sobre el commit funcional `da90f183b6d41ca7ef152eb8004637839a206638` e integrado mediante `51e2fdf47841cce78a30a0189c3da3e3feff0c5c`, todo por aprobación expresa del Product Owner el 2026-10-17. `E3 — Esquema y persistencia del catálogo` está `ACCEPTED` sobre el commit funcional `56e2949523f6e4a6dedf76ac448d2cf60263e7d1` e integrado mediante `1549a4be80c87a1f7639a05ae66cda93efd10f3e`, incluida la corrección de `TransactionException`, por aprobación expresa del Product Owner el 2026-10-18; [CI #28](https://github.com/omarjtoscano/propractix-v2/actions/runs/39129965336) y [Build OCI release candidate #11](https://github.com/omarjtoscano/propractix-v2/actions/runs/39129965191) terminaron correctamente, y `dependency-and-filesystem-scan`, incluido Trivy, está en verde. `E4 — Parser e importación administrativa` está `ACCEPTED` por aprobación expresa del Product Owner el 2026-10-22 sobre el commit revisado `700ac21de60748dce3365ba9209288e8b5108926`, con [CI #34](https://github.com/omarjtoscano/propractix-v2/actions/runs/39282934222), incluido Trivy, y [Build OCI release candidate #17](https://github.com/omarjtoscano/propractix-v2/actions/runs/39282934186) correctos. La integración de E4 fue confirmada mediante `9d128cc3df8c2a90177b1f18cea47708d8abfc03` el 2026-10-22; E5A está `ACCEPTED` por aprobación expresa del Product Owner el 2026-10-23 sobre `6cc21e6c034b9c32db3f22ebb8b977f4250614cd`, y E5B está `ACCEPTED` por aprobación expresa del Product Owner el 2026-10-23 sobre `53d15ffb779d2b8e2a6680cba0388bddd3cebd30`; E5C está `ACCEPTED` por aprobación expresa del Product Owner el 2026-10-23 sobre `8a0a46a293b9b2d9482e92c05161f8b7b57b04e2`; E6 está `ACCEPTED` por aprobación expresa del Product Owner el 2026-10-25 sobre `de269313888d912807536b5805e9e2c054955347`; E7 está `ACCEPTED` por aprobación expresa del Product Owner el 2026-10-26 sobre `d1db0ddf925a441ba8370d9a10b1f6cac5ffeff2`; E8 está `ACCEPTED` por aprobación expresa del Product Owner el 2026-11-01 sobre `fc9660e997df990d08677f6a55d91d57f92ef9c7`; E9 está `ACCEPTED` e I1-H02 `DONE / ACCEPTED` por aprobación expresa del PO el 2026-11-02 sobre `9c3c6cdb3ad44fb4b289208f073a1f76694cbf84`; solo actualización documental en la misma rama/PR #19, sin merge, H03 ni AWS. I1-H03 y posteriores conservan sus gates y predecesoras, y cada endpoint público nuevo necesita una entrada de política propia revisada y aprobada. `B0`, `P0`, `E0` y `CL0` permanecen pendientes y no constituyen trabajo actualmente autorizado. `CL0` no cambia y solo se cierra tras desplegar y verificar H05. Cerrar D0 o aceptar los ADR no habilita datos reales, correo real ni endpoints públicos mientras sus gates permanezcan pendientes.

### Baseline F0 aprobada

| Capacidad | Versión/decisión |
|---|---|
| React / React DOM | 19.3.0 |
| TypeScript | 7.0.2 |
| Vite / plugin React | 8.3.0 / 6.1.1 |
| Router | React Router DOM 7.18.3 |
| i18n | i18next 26.4.2 / react-i18next 17.0.13 |
| Estado/formularios | TanStack React Query 5.102.8, Zustand 5.0.15, React Hook Form 7.88.0 y Zod 4.6.2 |
| Cliente OpenAPI | `@hey-api/openapi-ts` 0.99.0, Fetch generado |
| Tests | Vitest 5.0.0, Testing Library React 16.3.3, user-event 14.6.7 y Playwright 1.63.0 |

`package-lock.json` es obligatorio y CI usa `npm ci`. Los cambios mayores, el router, el generador o una nueva librería estructural requieren actualizar un ADR; menores/parches requieren pull request, pruebas y verificación del cliente generado.

### Contenido obligatorio de S0

Antes de exponer una operación pública, Seguridad y Operaciones registran por endpoint:

- límite, ventana y clave de configuración versionada;
- combinación de IP pseudonimizada, cuenta u otro sujeto permitido;
- versiones HMAC activas, TTL y procedimiento de rotación;
- comportamiento fail-closed y excepción operativa explícita, si existiera;
- `429 rate_limited`, `Retry-After` y copy resuelto por i18n;
- métricas, umbrales, alertas y runbook sin PII;
- pruebas de límite, recuperación, concurrencia y caída del adapter.

La decisión aprobada se documenta en
[`s0-public-endpoints.md`](s0-public-endpoints.md), se materializa como
configuración en
[`public-endpoint-rate-limits-v1.yaml`](../policies/public-endpoint-rate-limits-v1.yaml)
y se opera mediante el
[`runbook de rate limiting`](../operations/rate-limiting-runbook.md). Solo
incluye `searchAcademicInstitutions`, correspondiente a
`GET /api/v1/academic-institutions`. No fija valores para H03-H06. Cada historia
posterior deberá añadir y aprobar su propia entrada antes de exponer otro
endpoint; cerrar S0 no constituye una autorización general.

Antes de exponer el primer registro con datos reales deben estar resueltos:

- política versionada de dominios empresariales admitidos y comportamiento fail-closed;
- comprobación técnica principal de ruta de correo con resultados `MAIL_CAPABLE`, `NO_MAIL_ROUTE` e `INDETERMINATE`, sin rechazo por fallo de infraestructura;
- finalidad y datos mínimos;
- responsable y contacto de privacidad;
- base jurídica validada;
- aviso versionado y aprobado;
- conservación de onboarding abandonado, verificaciones, idempotencia, outbox y auditoría;
- tratamiento de derechos y eliminación;
- distinción entre información, términos, consentimiento opcional y marketing.

En local/test se usa una fixture claramente no productiva. `staging` usa exclusivamente `docs/policies/staging-synthetic-privacy-fixture-v1.yaml`, aislada de datos reales y no promovible. Producción nunca admite esas fixtures: si no existe aviso real `APPROVED` vigente, el API devuelve `503 privacy_policy_unavailable` antes de aceptar el body personal.

### Baseline local aprobada

ADR-012 gobierna la aceptación de H01–H05:

- PostgreSQL 16 es la única base de datos local;
- Mailpit captura correo sintético sin relay externo;
- secretos sintéticos se montan como archivos y Spring los consume mediante config tree;
- LocalStack solo arranca con el perfil opcional `aws-contract` para contratos de adapters AWS;
- ninguna aceptación de H01, H02, H03, H04 o H05 exige credenciales, red o recursos AWS.

## 3. Alcance

Incluye:

- fundación reproducible, CI y límites arquitectónicos;
- catálogo consultable de universidades españolas;
- onboarding autónomo de empresa y primer administrador;
- verificación de correo y estados empresariales separados;
- login, refresh, logout y selección de empresa;
- lectura y edición mínima de “mi empresa” con aislamiento tenant;
- onboarding autónomo de estudiante;
- declaración de universidad y titulación;
- frontend mínimo accesible en español e inglés;
- OpenAPI y cliente TypeScript generado;
- observabilidad y pruebas E2E.

No incluye ofertas, candidaturas, entrevistas, prevalidación universitaria, convenios, firmas, prácticas, gates G1–G6, facturación, analytics ni workspace universitario.

## 4. Context map

```mermaid
flowchart TD
    WEB["Cliente web"] --> ID["Identity"]
    WEB --> ORG["Organization"]
    WEB --> INST["Academic Institution"]
    WEB --> STU["Student"]
    ORG --> ID
    STU --> ID
    ORG --> COMP["Compliance: ML-15"]
    STU --> COMP
    STU --> INST
    ID --> NOTIF["Notifications"]
```

Las flechas van del consumidor al proveedor de un contrato público o capacidad; no representan acceso a tablas internas. `identity` prepara destinatario y enlace en memoria y solicita la entrega a `notifications`; no existe la dependencia inversa. `platform` implementa outbox, idempotencia, rate limiting, auditoría y observabilidad por debajo de los puertos, sin aparecer como actor de negocio.

## 5. Modelo mínimo de datos

| Contexto | Tabla | Propósito |
|---|---|---|
| Identity | `identity_user_account` | Cuenta global, correo normalizado y estado. |
| Identity | `identity_password_credential` | Hash versionado de contraseña. |
| Identity | `identity_email_verification` | Verificación, expiración y consumo atómico. |
| Identity | `identity_refresh_session` | Familias refresh y tenant activo opcional. |
| Organization | `organization_company` | Empresa/tenant, país, locale y estado de verificación. |
| Organization | `organization_company_tax_fingerprint` | Blind indexes por empresa y versión HMAC activa para evitar duplicados durante rotaciones. |
| Organization | `organization_membership` | Usuario, tenant, rol, estado y versión. |
| Organization | `organization_company_onboarding` | Process manager y referencia autoritativa del aviso resuelta por servidor. |
| Student | `student_profile` | Identidad funcional del estudiante asociada a `UserId`. |
| Student | `student_onboarding` | Process manager y referencia autoritativa del aviso resuelta por servidor. |
| Student | `student_academic_declaration` | Institución seleccionada/opcional y titulación declarada. |
| Academic Institution | `academicinstitution_institution` | Universidad catalogada con `AcademicInstitutionId` interno UUID v4 y referencia externa `sourceSystem` + `sourceRecordId`. |
| Academic Institution | `academicinstitution_catalog_import` | `sourceUrl`, `retrievedAt`, `sourceAttribution`, `artifactHash`, `sourceDownloadHash` opcional y resultado de importación. |
| Compliance | `compliance_privacy_notice` | Aviso, finalidad, versión, vigencia y aprobación. |
| Platform | `platform_outbox_event` | Efectos durables. |
| Platform | `platform_event_consumption` | Deduplicación de consumidores. |
| Platform | `platform_idempotency_record` | Idempotencia sin almacenar requests sensibles. |
| Platform | `platform_security_audit` | Auditoría append-only de acciones sensibles. |
| Platform | `platform_rate_limit_bucket` | Ventanas y contadores por fingerprints HMAC con TTL. |

La migración de cada historia solo crea tablas necesarias para esa historia. No se crearán tablas futuras vacías.

## 6. Recorrido empresarial durable

```mermaid
sequenceDiagram
    actor Admin as Representante
    participant Web
    participant Org as Organization
    participant Id as Identity
    participant Mail as Notifications
    Admin->>Web: Envía empresa, país, locale y correo; sin contraseña
    Web->>Org: POST onboarding + idempotencia
    Org-->>Web: 202 genérico
    Org->>Id: ProvisioningRequested(OnboardingId)
    Id->>Mail: Entrega transitoria de enlace
    Mail-->>Admin: Enlace de propósito único
    Admin->>Id: Verifica correo y crea contraseña
    Id->>Org: AccountEmailVerified
    Org->>Org: Membership activa y Company SELF_DECLARED
```

Si el correo ya pertenece a una cuenta, la respuesta continúa siendo genérica y se envía al propietario un flujo seguro para autenticarse y continuar el onboarding; no se enlaza por coincidencia silenciosa.

## 7. Historias en orden

### Matriz historia → ADR y gates de entrada

| Historia | ADR aplicables | Gates/predecesoras antes de empezar |
|---|---|---|
| I1-H01 | ADR-001, ADR-002, ADR-006, ADR-007, ADR-008, ADR-009 y ADR-012 | `D0_DECISIONS` cerrado. ADR-004 se difiere hasta la primera historia que use IDs, reloj o concurrencia. `CL0_CLOUD_STAGING` no bloquea el inicio ni el cierre local. |
| I1-H02 | ADR-001, ADR-002, ADR-004, ADR-005, ADR-006, ADR-007, ADR-008, ADR-009 y ADR-012 | H01 + `C0_CATALOG` + `F0_CLIENT_BASELINE` + `S0_PUBLIC_ENDPOINTS`. |
| I1-H03 | ADR-001 a ADR-009 y ADR-012 | H01 + `B0_COMPANY_EMAIL_POLICY` + `P0_PRIVACY` + entrada propia de rate limiting revisada y aprobada. |
| I1-H04 | ADR-001 a ADR-009 y ADR-012 | H03 + `E0_EMAIL` + entradas propias de rate limiting revisadas y aprobadas. |
| I1-H05 | ADR-001 a ADR-009 y ADR-012 | H04 + entradas propias de rate limiting revisadas y aprobadas. |
| I1-H06 | ADR-001 a ADR-009 | H04 + H05 + `P0_PRIVACY` + entrada propia de rate limiting revisada y aprobada. |
| I1-H07 | ADR-001 a ADR-009 | H02 + H06. |

La matriz identifica adopción documental. La conformidad de cada ADR se demuestra en las pruebas y evidencias de la historia; aceptar un ADR no da por ejecutadas esas pruebas.

### I1-H01 — Fundación ejecutable mínima

**Estado:** `DONE / ACCEPTED`. Evidencia: [aceptación de I1-H01](../reviews/aceptacion-i1-h01.md).

**Actor y valor:** equipo de desarrollo; puede construir y probar localmente una base reproducible y empaquetable.

**Contextos:** ninguno de negocio; configuración y guardrails.

**Precondición:** `D0_DECISIONS` cerrado y ADR-001, ADR-002, ADR-006, ADR-007, ADR-008 y ADR-009 aceptados. H01 no crea todavía las primitivas de ADR-004; se incorporan en H02, donde tienen un consumidor real. `CL0_CLOUD_STAGING` puede permanecer pendiente durante toda H01.

**Resultado observable:** checkout limpio compila con JDK 21, ejecuta migraciones en PostgreSQL 16 local, expone health/readiness mínimos, falla CI ante una dependencia arquitectónica prohibida y produce imágenes OCI y Compose portables, verificables sin AWS.

**Incluye:**

- perfiles `local`, `test`, `staging`, `production` con diferencias mínimas;
- configuración tipada y validada; secretos locales sintéticos montados como archivos y consumidos mediante Spring config tree;
- PostgreSQL 16 y Mailpit en el perfil local; LocalStack únicamente en el perfil opcional `aws-contract`;
- catálogo de países/locales y fallback configurable, sin etiquetas de UI en código;
- Flyway y `ddl-auto=validate`;
- ArchUnit con reglas ADR-001/002;
- logging JSON y `correlationId` básico;
- workflow CI backend, análisis de secretos y `git diff --check`;
- imágenes OCI multi-arquitectura o compatibles con la arquitectura aprobada, etiquetadas por SHA y fijadas por digest en un manifiesto de release;
- Docker Compose portable con Caddy, PostgreSQL no publicado, límites de recursos y configuración externa;
- contrato/manifiesto de despliegue preparado para GitHub Environment, OIDC, migración, readiness, smoke y rollback, cuya integración AWS pertenece al plan de `CL0`;
- backup lógico y procedimiento de restauración probados localmente con datos sintéticos; la copia S3 se valida en `CL0`;
- benchmark BCrypt documentado;
- esqueleto del contrato OpenAPI y pipeline de validación sin endpoints funcionales.

**Fuera:** tablas de negocio, registro, auth y frontend funcional.

**Pruebas/aceptación:** Maven Wrapper, contexto Spring, migración vacía, PostgreSQL 16/Testcontainers, Mailpit sin relay, health/readiness sin secretos, config tree montado, violación ArchUnit de prueba controlada, `docker compose config` con `aws-contract` ausente por defecto, build de imágenes ARM64, ausencia de secretos, manifiesto inmutable, backup/restore local y validación estática/dry-run del contrato de workflow. Ninguna prueba AWS forma parte del cierre local de H01.

**Migración:** solo baseline técnico si es imprescindible; no crear tablas futuras.

### I1-H02 — Catálogo institucional consultable

**Integración confirmada por el PO (2026-11-02):** `f387f260acc0b32ed8a85373cf12d45476371ebe` (PR #19); aceptación local `DONE / ACCEPTED` conservada. Los párrafos siguientes registran las condiciones históricas de cada entrega. La autorización vigente es solo el plan documental de H03 indicado al inicio.

**Estado:** `DONE / ACCEPTED` localmente desde el 2026-11-02 sobre `9c3c6cdb3ad44fb4b289208f073a1f76694cbf84`. E1, E2, E3 y `E4 — Parser e importación administrativa` están `ACCEPTED`. La integración de E4 fue confirmada mediante `9d128cc3df8c2a90177b1f18cea47708d8abfc03` el 2026-10-22; E5A está `ACCEPTED` por aprobación expresa del Product Owner el 2026-10-23 sobre `6cc21e6c034b9c32db3f22ebb8b977f4250614cd`, y E5B está `ACCEPTED` por aprobación expresa del Product Owner el 2026-10-23 sobre `53d15ffb779d2b8e2a6680cba0388bddd3cebd30`; E5C está `ACCEPTED` por aprobación expresa del Product Owner el 2026-10-23 sobre `8a0a46a293b9b2d9482e92c05161f8b7b57b04e2`; E6 está `ACCEPTED` por aprobación expresa del Product Owner el 2026-10-25 sobre `de269313888d912807536b5805e9e2c054955347`; E7 está `ACCEPTED` por aprobación expresa del Product Owner el 2026-10-26 sobre `d1db0ddf925a441ba8370d9a10b1f6cac5ffeff2`; E8 está `ACCEPTED` por aprobación expresa del Product Owner el 2026-11-01 sobre `fc9660e997df990d08677f6a55d91d57f92ef9c7`; E9 está `ACCEPTED` e I1-H02 `DONE / ACCEPTED` por aprobación expresa del PO el 2026-11-02 sobre `9c3c6cdb3ad44fb4b289208f073a1f76694cbf84`; solo actualización documental en la misma rama/PR #19, sin merge, H03 ni AWS. H01 está `DONE / ACCEPTED`, y `F0_CLIENT_BASELINE`, `C0_CATALOG` y `S0_PUBLIC_ENDPOINTS` están `CLOSED`.

**Aceptación de E1:** el Product Owner aprobó E1 el 2026-10-17 sobre el commit funcional `ff7567a3bed1cd4465925f983f58fcaf09c7c1f1`. [CI #22](https://github.com/omarjtoscano/propractix-v2/actions/runs/39019138180) y [Build OCI release candidate #5](https://github.com/omarjtoscano/propractix-v2/actions/runs/39019138091) terminaron correctamente; `dependency-and-filesystem-scan`, incluido Trivy, está en verde. Esta aceptación parcial no cierra I1-H02 ni modifica `CL0_CLOUD_STAGING`.

**Aceptación de E2:** el Product Owner aprobó E2 el 2026-10-17 sobre el commit funcional `da90f183b6d41ca7ef152eb8004637839a206638`, implementado en `feature/i1-h02-e2-application-ports`, y confirmó su integración en `increment/01-company-identity-catalog` mediante `51e2fdf47841cce78a30a0189c3da3e3feff0c5c`. [CI #25](https://github.com/omarjtoscano/propractix-v2/actions/runs/39041561127) y [Build OCI release candidate #8](https://github.com/omarjtoscano/propractix-v2/actions/runs/39041561164) terminaron correctamente; `dependency-and-filesystem-scan`, incluido Trivy, está en verde. Esta aceptación parcial no cerró I1-H02 y autorizó exclusivamente E3 en ese momento; E4 fue autorizada después de aceptar e integrar E3. E5B está `ACCEPTED` por aprobación expresa del Product Owner el 2026-10-23 sobre `53d15ffb779d2b8e2a6680cba0388bddd3cebd30`; E5C está `ACCEPTED` por aprobación expresa del Product Owner el 2026-10-23 sobre `8a0a46a293b9b2d9482e92c05161f8b7b57b04e2`; E6 está `ACCEPTED` por aprobación expresa del Product Owner el 2026-10-25 sobre `de269313888d912807536b5805e9e2c054955347`; E7 está `ACCEPTED` por aprobación expresa del Product Owner el 2026-10-26 sobre `d1db0ddf925a441ba8370d9a10b1f6cac5ffeff2`; E8 está `ACCEPTED` por aprobación expresa del Product Owner el 2026-11-01 sobre `fc9660e997df990d08677f6a55d91d57f92ef9c7`; E9 está `ACCEPTED` e I1-H02 `DONE / ACCEPTED` por aprobación expresa del PO el 2026-11-02 sobre `9c3c6cdb3ad44fb4b289208f073a1f76694cbf84`; solo actualización documental en la misma rama/PR #19, sin merge, H03 ni AWS, y `CL0_CLOUD_STAGING` no cambia.

**Aceptación de E3:** el Product Owner aprobó E3 el 2026-10-18 sobre el commit funcional `56e2949523f6e4a6dedf76ac448d2cf60263e7d1` y confirmó su integración en `increment/01-company-identity-catalog` mediante `1549a4be80c87a1f7639a05ae66cda93efd10f3e`, incluida la corrección del tratamiento de `TransactionException` en los adapters de publicación y consulta. [CI #28](https://github.com/omarjtoscano/propractix-v2/actions/runs/39129965336) y [Build OCI release candidate #11](https://github.com/omarjtoscano/propractix-v2/actions/runs/39129965191) terminaron correctamente; `dependency-and-filesystem-scan`, incluido Trivy, está en verde, con 96 pruebas, 0 fallos y 1 benchmark omitido. Aquella aceptación parcial mantuvo I1-H02 `IN_PROGRESS`, autorizó exclusivamente E4 y no modifica `CL0_CLOUD_STAGING`.

**Autorización de E4:** el Product Owner autorizó expresamente el 2026-10-18 comenzar exclusivamente `E4 — Parser e importación administrativa` en `feature/i1-h02-e4-catalog-import`, desde el commit de integración de E3 `1549a4be80c87a1f7639a05ae66cda93efd10f3e`. E4 fue aceptada posteriormente según la aprobación siguiente.

**Aceptación de E4:** el Product Owner aprobó E4 el 2026-10-22 sobre el commit revisado `700ac21de60748dce3365ba9209288e8b5108926` en `feature/i1-h02-e4-catalog-import`. [CI #34](https://github.com/omarjtoscano/propractix-v2/actions/runs/39282934222), [dependency-and-filesystem-scan, incluido Trivy](https://github.com/omarjtoscano/propractix-v2/actions/runs/39282934222/job/118160825110) y [Build OCI release candidate #17](https://github.com/omarjtoscano/propractix-v2/actions/runs/39282934186) terminaron correctamente sobre ese SHA. Véase la [evidencia E4](../reviews/i1-h02-e4-catalog-import-evidence.md). I1-H02 permanecía `IN_PROGRESS` en aquella entrega; E5B está `ACCEPTED` por aprobación expresa del Product Owner el 2026-10-23 sobre `53d15ffb779d2b8e2a6680cba0388bddd3cebd30`; E5C está `ACCEPTED` por aprobación expresa del Product Owner el 2026-10-23 sobre `8a0a46a293b9b2d9482e92c05161f8b7b57b04e2`; E6 está `ACCEPTED` por aprobación expresa del Product Owner el 2026-10-25 sobre `de269313888d912807536b5805e9e2c054955347`; E7 está `ACCEPTED` por aprobación expresa del Product Owner el 2026-10-26 sobre `d1db0ddf925a441ba8370d9a10b1f6cac5ffeff2`; E8 está `ACCEPTED` por aprobación expresa del Product Owner el 2026-11-01 sobre `fc9660e997df990d08677f6a55d91d57f92ef9c7`; E9 está `ACCEPTED` e I1-H02 `DONE / ACCEPTED` por aprobación expresa del PO el 2026-11-02 sobre `9c3c6cdb3ad44fb4b289208f073a1f76694cbf84`; solo actualización documental en la misma rama/PR #19, sin merge, H03 ni AWS. El Product Owner confirmó después la integración de E4 mediante `9d128cc3df8c2a90177b1f18cea47708d8abfc03` y autorizó exclusivamente E5A el 2026-10-22. `CL0_CLOUD_STAGING` permanece `PENDING`.

**Aceptación de E5A:** el Product Owner aprobó expresamente E5A el 2026-10-23 sobre el commit funcional `6cc21e6c034b9c32db3f22ebb8b977f4250614cd`. [CI #37](https://github.com/omarjtoscano/propractix-v2/actions/runs/39809605429), incluido Trivy, y [Build OCI release candidate #20](https://github.com/omarjtoscano/propractix-v2/actions/runs/39809605488) terminaron correctamente sobre ese SHA. Véase la [evidencia E5A](../reviews/i1-h02-e5a-rate-limit-foundation-evidence.md). I1-H02 permanecía `IN_PROGRESS` en aquella entrega; E5B está `ACCEPTED` por aprobación expresa del Product Owner el 2026-10-23 sobre `53d15ffb779d2b8e2a6680cba0388bddd3cebd30`; E5C está `ACCEPTED` por aprobación expresa del Product Owner el 2026-10-23 sobre `8a0a46a293b9b2d9482e92c05161f8b7b57b04e2`; E6 está `ACCEPTED` por aprobación expresa del Product Owner el 2026-10-25 sobre `de269313888d912807536b5805e9e2c054955347`; E7 está `ACCEPTED` por aprobación expresa del Product Owner el 2026-10-26 sobre `d1db0ddf925a441ba8370d9a10b1f6cac5ffeff2`; E8 está `ACCEPTED` por aprobación expresa del Product Owner el 2026-11-01 sobre `fc9660e997df990d08677f6a55d91d57f92ef9c7`; E9 está `ACCEPTED` e I1-H02 `DONE / ACCEPTED` por aprobación expresa del PO el 2026-11-02 sobre `9c3c6cdb3ad44fb4b289208f073a1f76694cbf84`; solo actualización documental en la misma rama/PR #19, sin merge, H03 ni AWS; `CL0_CLOUD_STAGING` sigue `PENDING`. La integración de E5A fue confirmada por el Product Owner el 2026-10-23 mediante `8f8f1b0bda8c9d066ba4751272939b4ae5cf6590`.

**Aceptación local de E9 e I1-H02 (2026-11-02):** aprobación expresa del PO sobre
`9c3c6cdb3ad44fb4b289208f073a1f76694cbf84`. E9 está `ACCEPTED`; H02 `DONE / ACCEPTED`.
El PO confirma CI, Trivy y Build OCI verdes sobre ese SHA. ChatGPT figura como
revisor técnico asistido en este chat, con contraste del mapeo el 2026-11-01 y
revisión final favorable el 2026-11-02; la decisión de aceptación es del PO.
Solo se autoriza registro documental y cuerpo de PR #19, commit y push en la
misma rama. CSV, código y resultados originales intactos. PR Draft y sin merge;
H03 no está autorizada; CL0 sigue `PENDING`, sin AWS. Los nuevos checks
documentales los verifica el PO, sin espera ni supervisión del agente.
[Aceptación H02](../reviews/aceptacion-i1-h02.md).

**Actor y valor:** visitante/estudiante; encuentra una universidad española sin que esta se registre.

**Contexto propietario:** `academicinstitution`. Owners del dato: Producto + Datos mediante `C0_CATALOG`.

**Autorización de E5A:** el Product Owner autorizó exclusivamente E5A el 2026-10-22, desde la rama de incremento actualizada con E4 integrada. Su alcance y exclusiones se registran en el [plan de ejecución H02](i1-h02-execution-plan.md#e5a--policy-loader-configuración-ip-hmac-y-secretos). E5A está `ACCEPTED` desde el 2026-10-23 sobre `6cc21e6c034b9c32db3f22ebb8b977f4250614cd` por aprobación expresa del Product Owner; I1-H02 permanecía `IN_PROGRESS` en aquella entrega y su integración fue confirmada mediante `8f8f1b0bda8c9d066ba4751272939b4ae5cf6590`; `CL0_CLOUD_STAGING` permanece `PENDING`.

**Aceptación de E5B:** el Product Owner aprobó expresamente E5B el 2026-10-23 sobre el commit funcional `53d15ffb779d2b8e2a6680cba0388bddd3cebd30`. [CI #39](https://github.com/omarjtoscano/propractix-v2/actions/runs/39970611118), [Trivy / dependency-and-filesystem-scan](https://github.com/omarjtoscano/propractix-v2/actions/runs/39970611118/job/120471971801) y [Build OCI release candidate #22](https://github.com/omarjtoscano/propractix-v2/actions/runs/39970610896) terminaron correctamente sobre ese SHA: 209 pruebas, 0 fallos, 0 errores y 1 benchmark omitido. La [evidencia E5B](../reviews/i1-h02-e5b-rate-limit-persistence-evidence.md) registra la aceptación. I1-H02 permanecía `IN_PROGRESS` en aquella entrega, E5C está `ACCEPTED` por aprobación expresa del Product Owner el 2026-10-23 sobre `8a0a46a293b9b2d9482e92c05161f8b7b57b04e2`; E6 está `ACCEPTED` por aprobación expresa del Product Owner el 2026-10-25 sobre `de269313888d912807536b5805e9e2c054955347`; E7 está `ACCEPTED` por aprobación expresa del Product Owner el 2026-10-26 sobre `d1db0ddf925a441ba8370d9a10b1f6cac5ffeff2`; E8 está `ACCEPTED` por aprobación expresa del Product Owner el 2026-11-01 sobre `fc9660e997df990d08677f6a55d91d57f92ef9c7`; E9 está `ACCEPTED` e I1-H02 `DONE / ACCEPTED` por aprobación expresa del PO el 2026-11-02 sobre `9c3c6cdb3ad44fb4b289208f073a1f76694cbf84`; solo actualización documental en la misma rama/PR #19, sin merge, H03 ni AWS y `CL0_CLOUD_STAGING` `PENDING`; la PR #13 está integrada mediante `7bd7bf6b4191d92cfe39864333ce5b5c3467115a`, confirmado por el Product Owner el 2026-10-23.

**Autorización de E5B:** el Product Owner confirmó el 2026-10-23 la integración de E5A mediante `8f8f1b0bda8c9d066ba4751272939b4ae5cf6590` y autorizó exclusivamente E5B en `feature/i1-h02-e5b-rate-limit-persistence`, creada desde la rama de incremento actualizada. Las precondiciones están satisfechas. Comprende migración V2 forward-only, admisión JDBC atómica, rotación, expiración/limpieza, health/readiness, métricas y pruebas PostgreSQL 16. Autoriza commit, push y Draft PR, con CI, Trivy y Build OCI sobre el SHA final. E5B fue aceptada posteriormente por el Product Owner el 2026-10-23 sobre `53d15ffb779d2b8e2a6680cba0388bddd3cebd30`; I1-H02 está `DONE / ACCEPTED` y la PR #13 está integrada mediante `7bd7bf6b4191d92cfe39864333ce5b5c3467115a`, confirmado por el Product Owner el 2026-10-23. E5C está `ACCEPTED` por aprobación expresa del Product Owner el 2026-10-23 sobre `8a0a46a293b9b2d9482e92c05161f8b7b57b04e2`; E6 está `ACCEPTED` por aprobación expresa del Product Owner el 2026-10-25 sobre `de269313888d912807536b5805e9e2c054955347`; E7 está `ACCEPTED` por aprobación expresa del Product Owner el 2026-10-26 sobre `d1db0ddf925a441ba8370d9a10b1f6cac5ffeff2`; E8 está `ACCEPTED` por aprobación expresa del Product Owner el 2026-11-01 sobre `fc9660e997df990d08677f6a55d91d57f92ef9c7`; E9 está `ACCEPTED` e I1-H02 `DONE / ACCEPTED` por aprobación expresa del PO el 2026-11-02 sobre `9c3c6cdb3ad44fb4b289208f073a1f76694cbf84`; solo actualización documental en la misma rama/PR #19, sin merge, H03 ni AWS; `CL0_CLOUD_STAGING` permanece `PENDING`.

**Autorización de E5C:** el Product Owner confirmó el 2026-10-23 la integración
de E5B mediante `7bd7bf6b4191d92cfe39864333ce5b5c3467115a` (PR #13) y autorizó
exclusivamente E5C en `feature/i1-h02-e5c-http-rate-limit`, creada desde la rama
de incremento actualizada. Comprende filtro HTTP posterior a correlación y
anterior a seguridad/controlador, 429/503, saneamiento Caddy y pruebas locales
de seguridad/privacidad con controladores exclusivos de pruebas. Autoriza
commit, push y Draft PR con CI, Trivy y Build OCI sobre el SHA final.
E5C fue aceptada posteriormente por el Product Owner sobre
`8a0a46a293b9b2d9482e92c05161f8b7b57b04e2`; I1-H02 permanecía `IN_PROGRESS` en aquella entrega. S0 y sus límites,
las migraciones aplicadas y `CL0_CLOUD_STAGING` (`PENDING`) permanecen intactos.
El alcance de esa entrega excluyó endpoint funcional, OpenAPI, frontend, RUCT
real y AWS. La autorización posterior de E6 se registra a continuación. Véase la [evidencia E5C](../reviews/i1-h02-e5c-http-rate-limit-evidence.md).

**Aceptación de E5C:** el Product Owner aprobó expresamente E5C el 2026-10-23
sobre el commit funcional `8a0a46a293b9b2d9482e92c05161f8b7b57b04e2`. E5C queda
`ACCEPTED`; I1-H02 permanecía `IN_PROGRESS` en aquella entrega y `CL0_CLOUD_STAGING` `PENDING`.
El Product Owner confirmó después la integración de la PR #14 mediante
`6f8c906448116d621763f8b2e7b7484b2273fb77` el 2026-10-23.
El registro de aceptación anterior dejó CI, Trivy y Build OCI del SHA
documental pendientes de verificación del Product Owner. La confirmación
posterior de integración no se usa como evidencia de CI para E6.

**Autorización de E6:** el Product Owner confirmó la integración de E5C mediante
`6f8c906448116d621763f8b2e7b7484b2273fb77` el 2026-10-23 y autorizó exclusivamente
E6 en `feature/i1-h02-e6-catalog-rest-api` desde incremento actualizado.
Contrato OpenAPI primero, solo `GET /api/v1/academic-institutions`
(`searchAcademicInstitutions`), adapter REST, configuración tipada y pruebas
locales según el [plan H02](i1-h02-execution-plan.md#e6--openapi-problem-details-y-rest).
La autorización original permitió commit, push y Draft PR; no concedía
aceptación ni merge. La aceptación posterior se registra a continuación.
En aquella autorización, E7/posteriores, cliente generado/UI, RUCT real y AWS estaban fuera de alcance. S0 y migraciones
aplicadas sin cambios; `CL0_CLOUD_STAGING` permanece `PENDING`.

**Aceptación de E6:** el Product Owner aprobó expresamente E6 el 2026-10-25
sobre `de269313888d912807536b5805e9e2c054955347`, incluida la corrección de privacidad de
`sourceUrl`, en `feature/i1-h02-e6-catalog-rest-api`. E6 queda `ACCEPTED`;
I1-H02 permanecía `IN_PROGRESS` en aquella entrega. Véase la [evidencia E6](../reviews/i1-h02-e6-catalog-rest-api-evidence.md).
En el momento de aquella aceptación, la PR [#15](https://github.com/omarjtoscano/propractix-v2/pull/15) permanecía
Draft y sin merge; su integración posterior se registra a continuación. Se autoriza exclusivamente registrar esta aceptación,
actualizar evidencia y cuerpo de la PR, y realizar commit/push documental.
CI, Trivy y Build OCI del nuevo SHA quedan pendientes de verificación del
Product Owner, sin espera ni supervisión por el agente. Aquella aceptación no autorizaba E7 ni posteriores; `CL0_CLOUD_STAGING` permanece `PENDING`.

**Integración de E6 y autorización de E7 (2026-10-25):** el Product Owner
confirmó E6 integrada mediante `11dda0c9fb267b619c98baabd12465e143c43d53` (PR #15) y autorizó
exclusivamente E7 en `feature/i1-h02-e7-academic-institution-ui`, desde el incremento
actualizado. En aquella autorización E7 e I1-H02 permanecían `IN_PROGRESS`;
se autorizaron commit, push y Draft PR, sin aceptación ni merge.
CI, Trivy y Build OCI quedaban pendientes de verificación del Product Owner,
sin espera ni supervisión por el agente. E8 y posteriores, RUCT real y AWS no están
autorizados; `CL0_CLOUD_STAGING` permanece `PENDING`.
La excepción F0 autorizada conserva TypeScript 7.0.2 en la aplicación y
@hey-api/openapi-ts 0.99.0 con TypeScript 6.0.3 exclusivamente en un árbol aislado
del generador; véanse ADR-001 y la [evidencia E7](../reviews/i1-h02-e7-academic-institution-ui-evidence.md).
Los párrafos anteriores conservan las condiciones de las autorizaciones históricas.

**Aceptación de E7 (2026-10-26):** el Product Owner aprobó expresamente E7 sobre
el commit funcional [`d1db0ddf925a441ba8370d9a10b1f6cac5ffeff2`](https://github.com/omarjtoscano/propractix-v2/commit/d1db0ddf925a441ba8370d9a10b1f6cac5ffeff2)
y confirmó CI, Trivy y Build OCI en verde sobre ese SHA. E7 queda `ACCEPTED`;
I1-H02 permanecía `IN_PROGRESS` en aquella entrega. La [evidencia E7](../reviews/i1-h02-e7-academic-institution-ui-evidence.md)
registra la aprobación y atribuye la verificación remota al Product Owner.
El análisis local de SonarQube for IDE no acredita un Quality Gate remoto verde.
Solo se autoriza registrar la aceptación y actualizar documentación y cuerpo de la
[PR #16](https://github.com/omarjtoscano/propractix-v2/pull/16), con commit/push documental
en la misma rama. En aquella aceptación la PR permanecía Draft y sin fusionar; su integración posterior se registra a continuación. CI, Trivy y Build OCI
del nuevo commit documental quedan pendientes de verificación del Product Owner,
sin espera ni supervisión por el agente. Aquella aceptación no autorizaba E8, cambios funcionales
ni AWS; `CL0_CLOUD_STAGING` permanece `PENDING`.

**Integración de E7 y autorización de E8 (2026-10-26):** el Product Owner confirmó
E7 integrada mediante `63034a15c6f3013ac6e826a3171234eef32b7740` (PR #16). E7 permanece `ACCEPTED`;
en aquella autorización E8 e I1-H02 quedaban `IN_PROGRESS`. Se autorizó exclusivamente E8 conforme a los apartados
15 y 16.7 del [plan H02](i1-h02-execution-plan.md), en
`feature/i1-h02-e8-e2e-observability`, desde el incremento actualizado. Incluye
Playwright 1.63.0, servicios reales locales, fixtures sintéticas por CLI aceptada,
observabilidad, validación, evidencia, commit, push y Draft PR. CI, Trivy y Build OCI
los verifica el PO, sin espera ni supervisión del agente. SonarQube no añade otro gate.
Aquella autorización no incluía aceptación de E8, merge, E9, RUCT real ni AWS; `CL0_CLOUD_STAGING`
permanece `PENDING`. [Evidencia E8](../reviews/i1-h02-e8-e2e-observability-evidence.md).

**Aceptación de E8 (2026-11-01):** el Product Owner aprobó expresamente
E8 — E2E y observabilidad operable sobre el commit funcional
[`fc9660e997df990d08677f6a55d91d57f92ef9c7`](https://github.com/omarjtoscano/propractix-v2/commit/fc9660e997df990d08677f6a55d91d57f92ef9c7)
y confirmó CI, Trivy y Build OCI en verde sobre ese SHA. E8 queda `ACCEPTED`;
I1-H02 permanecía `IN_PROGRESS` en aquella entrega. La [evidencia E8](../reviews/i1-h02-e8-e2e-observability-evidence.md)
atribuye esa verificación remota al Product Owner. El análisis local de SonarQube
no acredita un Quality Gate remoto verde. Solo se autoriza registrar la aceptación
mediante cambios documentales y actualizar el cuerpo de la
[PR #17](https://github.com/omarjtoscano/propractix-v2/pull/17), con commit y push en
la misma rama. En aquella aceptación la PR permanecía Draft y sin fusionar. CI, Trivy y Build OCI del
nuevo commit documental quedan pendientes de verificación del Product Owner,
sin espera ni supervisión por el agente. Aquella aceptación no autorizaba E9, cambios funcionales ni AWS; `CL0_CLOUD_STAGING` permanece `PENDING`.

**Integraciones y primera fase de E9 (2026-11-01):** E8 permanece `ACCEPTED`
e integrada mediante `866c4c71511c181564b8f8d165c06759fcb4442b` (PR #17). El PO
confirma la PR #18 integrada mediante `3d339d1598c4a7deafedea3d4d9d78fc16c87088`
y autoriza E9 en `feature/i1-h02-e9-ruct-first-snapshot` desde ese incremento
actualizado. E9 e I1-H02 estaban `IN_PROGRESS` en aquella fase. La fase solo prepara exportación
oficial, original temporal, CSV/manifest, hashes y evidencia para segunda revisión,
parser/dry run existentes, borrador de aceptación y propuesta mínima UI ES/EN.
Se autorizan commit, push y Draft PR. No publicar en PostgreSQL hasta registrar
la segunda revisión del mapeo y obtener autorización de continuación. Sin aceptar
E9, cerrar H02, reabrir C0, ampliar análisis jurídico ni cambiar S0, migraciones,
OpenAPI, generador o AWS. `CL0_CLOUD_STAGING` permanece `PENDING`.
CI, Trivy y Build OCI los verifica el PO, sin espera ni supervisión del agente.
Véanse [evidencia E9](../reviews/i1-h02-first-snapshot-evidence.md) y
[aceptación H02](../reviews/aceptacion-i1-h02.md). Esta autorización
sustituye las restricciones históricas de no iniciar E9 registradas arriba.

**Continuación local de E9 (2026-11-01):** el PO aprueba el mapeo RUCT de PR #19
sobre `ad2a9ca6f05dfe35851dcc00f3cf568e034d64db5b63d4009a2029fe78633b04`.
La revisión técnica se registró inicialmente como referida por el PO. Su
trazabilidad asistida de ChatGPT y fechas se completa en la aceptación posterior.
Tras integrar PR #20 (`15eb4d03ae2e4a0834e5f2a808edb75b416eebc9`), la rama E9
se actualiza desde el incremento conservando Playwright y continúa en PR #19.
Autoriza publicar exclusivamente en local por CLI, verificar import ID/hash/
recuentos/única versión, búsqueda/paginación/no-op/conservación ante fallo,
implementar aviso neutral ES/EN conservando atribución/fecha/alcance, validar,
actualizar evidencia, commit y push. E9 e I1-H02 seguían `IN_PROGRESS` en aquella fase; entonces no aceptaba
E9/H02 ni autorizaba merge de PR #19 o AWS; CL0 sigue `PENDING`.
CI, Trivy y Build OCI los verifica el PO, sin espera ni supervisión del agente.
La restricción de preparación de la fase anterior queda sustituida por esta
continuación. Véase la [evidencia E9](../reviews/i1-h02-first-snapshot-evidence.md).

**Precondición:** H01 terminada, `F0_CLIENT_BASELINE`, `C0_CATALOG` y `S0_PUBLIC_ENDPOINTS` cerrados. Las precondiciones están satisfechas; E1, E2, E3, E4 y E5A han sido aceptadas por el Product Owner; I1-H02 está `DONE / ACCEPTED`. E5B está `ACCEPTED` por aprobación expresa del Product Owner el 2026-10-23 sobre `53d15ffb779d2b8e2a6680cba0388bddd3cebd30`; E5C está `ACCEPTED` por aprobación expresa del Product Owner el 2026-10-23 sobre `8a0a46a293b9b2d9482e92c05161f8b7b57b04e2`; E6 está `ACCEPTED` por aprobación expresa del Product Owner el 2026-10-25 sobre `de269313888d912807536b5805e9e2c054955347`; E7 está `ACCEPTED` por aprobación expresa del Product Owner el 2026-10-26 sobre `d1db0ddf925a441ba8370d9a10b1f6cac5ffeff2`; E8 está `ACCEPTED` por aprobación expresa del Product Owner el 2026-11-01 sobre `fc9660e997df990d08677f6a55d91d57f92ef9c7`; E9 está `ACCEPTED` e I1-H02 `DONE / ACCEPTED` por aprobación expresa del PO el 2026-11-02 sobre `9c3c6cdb3ad44fb4b289208f073a1f76694cbf84`; solo actualización documental en la misma rama/PR #19, sin merge, H03 ni AWS.

**Estado inicial/final:** importación gobernada publicada → resultados públicos paginados; el catálogo no crea afiliación ni elegibilidad.

**Contrato:**

- `GET /api/v1/academic-institutions?query=&cursor=&limit=`;
- cada `AcademicInstitution` usa un `AcademicInstitutionId` interno UUID v4 conforme a ADR-004; la identidad de dominio no se deriva de RUCT;
- `sourceSystem` y `sourceRecordId` forman la referencia externa; para RUCT, `sourceSystem=RUCT` y `sourceRecordId=<clave registral>`;
- puerto administrativo `PublishInstitutionCatalog` que recibe un CSV UTF-8 versionado con cabecera exacta `sourceSystem,sourceRecordId,officialName,countryCode,sourceStatus`; `sourceStatus` es opcional y no se infiere;
- metadatos de importación: `sourceUrl`, `retrievedAt`, `sourceAttribution` y `artifactHash` SHA-256 del CSV exacto importado; si se conserva el hash del fichero original descargado, se registra aparte como `sourceDownloadHash`;
- no se requieren aliases; las filas agregadas o ambiguas se omiten;
- la publicación es atómica y un fallo conserva la última versión válida; el rollback se realiza manualmente republicando un artefacto anterior;
- “no encontrada” crea una entrada manual separada y pendiente de verificación, nunca una fila automática del catálogo;
- OpenAPI design-first y cliente TypeScript generado;
- UI de búsqueda reutilizable, estados vacío/error/loading, ES/EN.

**Invariantes:** identidad interna UUID v4 independiente de la referencia externa; metadatos mínimos completos; `artifactHash` corresponde al CSV exacto importado; solo una versión publicada es consultable; una publicación fallida no reemplaza la última versión válida; “no encontrada” permanece separada del catálogo. No se exige alias ni se infiere `sourceStatus`.

**Errores:** formato básico inválido, metadatos mínimos ausentes, referencia externa duplicada dentro del artefacto, publicación concurrente, validación, rate limit configurado y fallo de catálogo sin exponer SQL. Una fila agregada o ambigua se omite y no invalida las demás filas correctas.

**Eventos:** `InstitutionCatalogPublished` solo si una importación cambia la versión publicada.

**Migraciones:** institution e import metadata. Sin tabla de titulaciones ni gobierno avanzado de catálogo.

**Criterios:** dado un artefacto válido y C0 aprobado por el Product Owner, al publicarlo todas las consultas observan una sola versión; dado un artefacto inválido, la versión anterior permanece disponible; una institución no encontrada se registra mediante la entrada manual separada y pendiente de verificación.

**Definition of Done específica:** crear, validar y publicar el primer snapshot real con sus metadatos mínimos forma parte de I1-H02; no es una precondición para autorizar su implementación. La actualización permanece manual en el MVP.

**Pruebas:** UUID interno y referencia externa, esquema CSV mínimo, metadatos y hashes diferenciados, omisión de filas agregadas o ambiguas, entrada manual separada, publicación atómica, conservación de la última versión válida, persistencia, paginación, OpenAPI, UI ES/EN, accesibilidad, paridad i18n, consulta sin crear usuarios y `429` con `Retry-After` según S0.

### I1-H03 — Registrar empresa y primer administrador

**Estado de ejecución (2026-12-08).** H03 `IN_PROGRESS`. E1, E2 y E3 `ACCEPTED`. E4 `NOT_AUTHORIZED / NOT_STARTED`. El PO autorizó las migraciones, los repositorios y las pruebas locales del [diseño aprobado](i1-h03-e3-persistence-design.md). [Evidencia de E3](../reviews/i1-h03-e3-persistence-evidence.md).

**Registro histórico del diseño de noviembre.** H03 `IN_PROGRESS`; E2 `ACCEPTED` por aprobación expresa del PO el 2026-11-07 sobre `7bd2fed1d06e9a45a041beeb59bb710018247a06`; E1 `ACCEPTED` e integrada por `e5c8461c124b284762b782f7a51c590e78b5fb6d`, confirmado por el PO el 2026-11-07. E2 integrada mediante `9409b77da81a715a4256c195f2c02bc0e04a4b9f` (PR #25), confirmada por el PO el 2026-11-08; rama/base de implementación E2 históricas `feature/i1-h03-e2-company-onboarding-application` / `7854d2f4bbb2d5d8fc1c21d3408431505c00b510`. Implementación E3+ `NOT_AUTHORIZED / NOT_STARTED`; solo se autoriza preparar la [propuesta de diseño E3](i1-h03-e3-persistence-design.md), `PROPOSED / PENDING_REVIEW`, desde el incremento actualizado en `docs/i1-h03-e3-persistence-design`, con commit/push y nueva Draft PR sin merge. [Evidencia E2](../reviews/i1-h03-e2-application-evidence.md). El [plan de ejecución](i1-h03-execution-plan.md) está `APPROVED` sobre `27b404c56b0d918e69c20b0319c6cc29daa92b89`, integrado por PR #21 / `b398694bf1a68b65c674efa579b9c468a207c464`. Las decisiones locales E1 aprobadas sobre `b097d0aced1764e88149fa618e598d8891c6b6cf` están integradas por PR #22 / `2e797ebfd5c22481ec0a21f4c0ca8d9933fffbbd`, confirmado por el PO el 2026-11-02. La autorización inicial del PO del 2026-11-02 permitió exclusivamente dominio y pruebas E1 locales con datos sintéticos en `feature/i1-h03-e1-company-domain`, documentación, commit/push y Draft PR, sin merge. [Evidencia E1](../reviews/i1-h03-e1-domain-evidence.md). La autorización histórica permitió aplicación/puertos E2 con dobles; E2 está ahora aceptada y la autorización de aquel momento era exclusivamente documental; sin dependencia ICU/normalizador ni E3 y posteriores. El contrato completo que sigue conserva entregas futuras no autorizadas. B0/P0/E0/entrada S0 de H03 pendientes, concreción ADR-003/007 pendiente antes de E5; ningún gate cerrado por E1, CL0 `PENDING`, sin AWS.

**Registro histórico de aceptación de E1 y evidencia (anterior a la integración confirmada arriba):** La revisión técnica asistida por Codex en este chat (2026-11-07) y la regresión del locale son distintas de la aprobación del PO. CI, Trivy y Build OCI en verde sobre `58c5a047708a5380ea6b8cecbbfc8c133b9f88d6` según confirmación expresa del PO; no se atribuye esa comprobación al agente. Las suites locales anteriores (`server:test` y `server:verify`: 413 pruebas, 0 fallos, 0 errores y 1 benchmark omitido; 94 casos de dominio) se ejecutaron en un workspace que incluía dos ajustes de imports del PO en pruebas H02 fuera del commit/PR. Se conservan esos ajustes fuera de la PR. Los checks del nuevo SHA documental los verificará e informará el PO, sin espera ni supervisión del agente. La aprobación corresponde exclusivamente al dominio E1; la PR #23 sigue Draft y sin merge. Solo se registra su aceptación documental, sin modificar gates ni autorizar E2. Véase la [evidencia E1](../reviews/i1-h03-e1-domain-evidence.md).

**Actor y valor:** representante empresarial; inicia adopción sin intervención universitaria.

**Propietario del proceso:** `organization.CompanyOnboarding`; un handler durable invoca el puerto idempotente de `identity` fuera de la transacción de `organization`, y los resultados regresan mediante eventos.

**Precondición:** H01 terminada; `B0_COMPANY_EMAIL_POLICY` y `P0_PRIVACY` cerrados, y entrada propia de rate limiting revisada y aprobada antes de usar datos reales o exponer el endpoint; rate limiting e idempotencia operativos. El cierre de S0 para H02 no satisface esta entrada.

**Estado final:** onboarding `EMAIL_PENDING` o estado recuperable. Una solicitud que supera guards y validaciones devuelve `202` genérico sin confirmar existencia del correo o de la empresa; las políticas indisponibles, el aviso obsoleto y las violaciones de entrada conservan sus códigos estables.

**Contrato/UI:**

- `POST /api/v1/company-onboardings` con `Idempotency-Key`;
- request exacto: `legalName`, `tradeName?`, `registeredCountry`, `taxIdentifierType`, `taxIdentifier`, `timeZone`, `preferredLocale?`, `administratorName`, `administratorEmail` y `privacyNoticeReference { noticeId, version }`;
- no admite contraseña, tenant, estado ni rol;
- formulario empresa separado, aviso versionado, términos diferenciados y todas las etiquetas desde i18n;
- pantalla “revisa tu correo”, sin polling público enumerador.

**País e idioma:** `registeredCountry` se valida contra el catálogo configurado. Puede conservar un país cuya jurisdicción legal aún no esté soportada; esto no habilita ofertas o prácticas. El tipo/validador fiscal se resuelve por registro de estrategias, no por condicionales en `Company`. `preferredLocale` debe estar soportado o se resuelve mediante país→locale y fallback configurado, inicialmente `es`.

**Correo empresarial:** `administratorEmail` se normaliza y su dominio exacto se evalúa con la versión activa de `CompanyEmailAdmissionPolicy`. Los dominios públicos/comunes configurados se rechazan con `company_email_domain_not_allowed`; una política ausente o inválida produce `company_email_policy_unavailable` y cierra H03. La lista no vive en Java, TypeScript o JSX y todos los mensajes se resuelven mediante i18n.

Después, `EmailDomainRoutingVerificationPort` actúa como comprobación técnica principal. `MAIL_CAPABLE` continúa normalmente; `NO_MAIL_ROUTE`, calculado después de considerar la ruta implícita admitida, mantiene la solicitud pendiente de verificación y programa una nueva comprobación; timeout, `SERVFAIL`, resolver caído o fallo equivalente devuelven `INDETERMINATE` y hacen lo mismo con backoff. Ninguno rechaza H03. No se identifica ni bloquea al proveedor MX: un dominio propio alojado en Google Workspace, Microsoft 365 u otro servicio sigue permitido. Una verificación de enlace completada resuelve el estado técnico pendiente del onboarding.

**Invariantes:** tenant generado por servidor; empresa inicia `SELF_DECLARED`; cuenta `PENDING_EMAIL` sin credencial; rol inicial fijo `COMPANY_OWNER`; no se aceptan IDs/roles del cliente; cuenta existente requiere `ONBOARDING_CONTINUATION` y autenticación/reautenticación.

**Duplicado empresarial:** país, tipo fiscal y fingerprints HMAC normalizados para todas las versiones activas impiden otro tenant automático. El API conserva `202`; no revela coincidencia ni realiza claim. La continuación exige miembro autenticado o caso administrativo con evidencia independiente. Una rotación mantiene lectura/escritura de versiones activas, backfill verificable y unicidad durante altas concurrentes.

**Aviso autoritativo:** después del binding y antes de idempotencia o escritura con PII, `organization` resuelve en `compliance` el aviso vigente para onboarding empresarial. La referencia enviada debe coincidir exactamente. Si fue sustituida o manipulada responde `409 privacy_notice_changed`; la UI presenta el aviso nuevo y solicita confirmación explícita. Solo se persiste la referencia devuelta por el servidor.

**Eventos:** `CompanyOnboardingSubmitted`, `EmailDomainRoutingRecheckRequested` cuando corresponda, `AdministratorProvisioningRequested`, resultado de provisioning y `EmailVerificationRequested`.

**Estados y fallos:** `SUBMITTED → IDENTITY_PENDING → EMAIL_PENDING → READY`; `NO_MAIL_ROUTE` o `INDETERMINATE` conservan la progresión, dejan una comprobación técnica recuperable y nunca producen `READY` sin consumir el enlace; errores recuperables conservan el estado anterior y backoff; error terminal pasa a `FAILED`; una verificación no completada dentro del TTL configurado inicial `P7D` pasa a `EXPIRED`. Mientras la retención ML-15 conserve el onboarding, un reenvío al mismo correo puede crear una verificación nueva y devolverlo a `EMAIL_PENDING`; cambiar correo o reclamar una empresa coincidente exige recuperación autenticada o caso administrativo.

**Migraciones:** onboarding, company, `organization_company_tax_fingerprint`, user sin credencial, privacidad aplicable, outbox, idempotencia, rate limiting y auditoría necesarias. La PII mínima del process manager se cifra y se elimina o redacta según el valor aprobado en ML-15.

**Criterios:** dado un request válido, dominio admitido, ruta `MAIL_CAPABLE`, aviso autoritativo coincidente y empresa no duplicada, responde `202` y llega a `EMAIL_PENDING`; dado el mismo caso con `NO_MAIL_ROUTE` o `INDETERMINATE`, devuelve igualmente `202`, conserva evidencia mínima y programa reintento; dado un retry con la misma clave/fingerprint, devuelve la misma operación; ante cuenta o empresa coincidente, la respuesta no cambia y no se crea ni enlaza otro tenant; solo un dominio bloqueado o una política indisponible impiden crear el onboarding por esta decisión; un aviso ausente, expirado, sustituido, manipulado o de finalidad equivocada no crea idempotencia derivada del body ni persiste PII. Toda la aceptación se ejecuta localmente con datos sintéticos y sin AWS.

**Pruebas:** invariantes, país/locale soportado y fallback, jurisdicción no soportada sin fallback legal, correo Gmail/Outlook/Hotmail u otro dominio de fixture bloqueado, normalización/case, coincidencia exacta, dominio corporativo con hosting externo permitido, política ausente fail-closed, `MAIL_CAPABLE`, ruta implícita admisible, `NO_MAIL_ROUTE`, timeout, `SERVFAIL`, resolver caído, `INDETERMINATE` no bloqueante, backoff, adapter DNS determinista sin Internet, códigos/i18n, transacciones separadas, eventos duplicados, idempotencia concurrente, `429`/`Retry-After`, enumeración, duplicado fiscal antes/durante/después de rotación HMAC, dos altas concurrentes, todos los casos del aviso autoritativo, rollback local, body tenant ignorado/rechazado y ausencia de contraseña/request en persistencia.

### I1-H04 — Verificar correo y crear credencial empresarial

**Actor y valor:** administrador pendiente; demuestra control del correo y puede completar el acceso.

**Contextos:** `identity`, `notifications` y reacción de `organization`.

**Precondición:** H03 terminada, `E0_EMAIL` cerrado y entradas propias de rate limiting revisadas y aprobadas antes de exponer verificación/reenvío o enviar correo real. El cierre de S0 para H02 no satisface estas entradas.

**Estado inicial/final:** cuenta `PENDING_EMAIL` → `ACTIVE`; onboarding `EMAIL_PENDING` → `READY`; membership activa; empresa continúa `SELF_DECLARED`.

**Contrato/UI:**

- el correo apunta a una ruta cliente con token en fragmento para evitar envío automático en logs/referer;
- el cliente elimina el fragmento del historial y ejecuta `POST /api/v1/email-verifications/complete` con token y contraseña nueva directamente contra `identity`;
- `POST /api/v1/email-verifications/resend` responde de forma genérica;
- pantallas válida, expirada, usada y reenvío, ES/EN.

**Entrega:** el outbox contiene solo `VerificationId`; un handler de `identity` recupera destinatario, genera JWS y llama al puerto de correo con datos transitorios. `notifications` no persiste destinatario/enlace/token ni consulta `identity`.

**Invariantes:** `INITIAL_CREDENTIAL_SETUP` permite crear una única credencial; `ONBOARDING_CONTINUATION` nunca cambia la credencial y exige autenticación/reautenticación; JWS sin PII, clave separada y TTL configurable; consumo y alta del hash atómicos; la contraseña no llega a idempotencia/eventos; reenvío invalida enlaces anteriores; outbox nunca contiene token utilizable.

**Eventos:** `AccountEmailVerified` y `CompanyOnboardingReady`.

**Migraciones:** verificación y credencial si no fueron creadas en H03; ninguna tabla propia de `notifications` en I1.

**Errores:** respuesta no enumeradora para token/reenvío, validación de contraseña, propósito inválido, expiración y `429 rate_limited` con `Retry-After`.

**Criterios:** dado un token válido y contraseña aceptable, se consume una vez, se crea el hash y la cuenta queda `ACTIVE`; un segundo consumo o un token invalidado nunca cambia credenciales; la empresa permanece `SELF_DECLARED`; verificación y reenvío respetan los límites aprobados en S0. La aceptación usa Mailpit y secretos sintéticos locales, sin correo real ni AWS.

**Pruebas:** token válido, firma inválida, propósito/audiencia incorrectos, contraseña inválida, expirado, doble consumo concurrente, reenvío, `429`/`Retry-After` por operación, datos transitorios no registrados, caída del relay y recuperación sin duplicar efectos de dominio.

### I1-H05 — Sesión y acceso a mi empresa

**Actor y valor:** administrador verificado; inicia sesión y administra únicamente su empresa.

**Contextos:** `identity` y `organization` mediante contratos públicos.

**Precondición:** H04 terminada y entradas propias de rate limiting revisadas y aprobadas antes de exponer login, refresh o selección de tenant. El cierre de S0 para H02 no satisface estas entradas.

**Estado final:** sesión refresh activa, access token en memoria y tenant autorizado seleccionado.

**Contrato/UI:**

- `POST /api/v1/auth/login`;
- `POST /api/v1/auth/refresh`;
- `POST /api/v1/auth/logout`;
- `POST /api/v1/auth/active-tenant`;
- `GET /api/v1/me`;
- `GET` y `PATCH /api/v1/companies/current`;
- login, selector de empresa y configuración mínima; etiquetas y mensajes desde i18n.

**Seguridad de selección:** `active-tenant` exige bearer y no usa refresh cookie. `refresh` usa cookie, CSRF y Origin; puede recibir un tenant preferido no secreto, pero vuelve a comprobar la membership. Toda lectura/escritura tenant-owned de I1 revalida membership en application y filtra tenant en persistencia.

**Idioma inicial:** preferencia explícita del usuario → locale empresarial → correspondencia configurada de `registeredCountry` → fallback configurado `es`. El resultado no altera jurisdicción ni reglas legales.

**Invariantes:** cuenta activa; membership vigente; tenant derivado; access JWT 10 minutos; refresh rotatorio máximo 30 días; CSRF/origin/cookies según ADR-007; versión optimista al editar empresa.

**Errores:** autenticación genérica, tenant no seleccionable, recurso no encontrado cross-tenant, concurrencia y rate limit.

**Eventos/auditoría:** login relevante, refresh reuse, tenant seleccionado, logout y cambio de empresa; sin datos sensibles.

**Migraciones:** refresh sessions y versión de membership/company.

**Criterios:** una cuenta con varias memberships solo obtiene un token tenant para una membership activa; revocarla impide selección, refresh y acceso a “mi empresa”; cambiar locale no cambia país ni jurisdicción. El recorrido navegable completo se acepta localmente sin AWS antes de cualquier promoción a `staging`.

**Pruebas:** login, claims, cookies, CORS, CSRF, Origin ausente/inválido, `active-tenant` sin bearer, refresh con tenant no autorizado, rotación concurrente, reuse detection, revocación de membresía, selección múltiple, `429`/`Retry-After` en login y demás operaciones públicas definidas por S0, fallback i18n y lectura/escritura negativa entre empresas A/B.

### I1-H06 — Registrar y verificar estudiante

**Actor y valor:** estudiante; crea una cuenta independiente de cualquier empresa.

**Propietario del proceso:** `student.StudentOnboarding`; `identity` provisiona o enlaza cuenta mediante flujo seguro.

**Estado inicial/final:** onboarding `SUBMITTED → IDENTITY_PENDING → EMAIL_PENDING → READY`; `StudentProfile` activo asociado a `UserId`; sin membership empresarial implícita.

**Contrato/UI:**

- `POST /api/v1/student-onboardings` con idempotencia;
- request exacto: `name`, `email`, `preferredLocale?` y `privacyNoticeReference { noticeId, version }`; no admite contraseña, tenant o rol;
- responde `202` genérico y reutiliza creación inicial de credencial/reenvío sin mezclar formularios;
- formulario y confirmación de estudiante con textos i18n.

**Precondición:** H04 y H05 terminadas; `P0_PRIVACY` cerrado y entrada propia de rate limiting revisada y aprobada antes de usar datos reales o exponer el endpoint. El cierre de S0 para H02 no satisface esta entrada.

**Invariantes:** correo único global; cuenta nueva usa `INITIAL_CREDENTIAL_SETUP`; cuenta existente usa `ONBOARDING_CONTINUATION` y exige autenticación/reautenticación; no se crea duplicado ni se enlaza silenciosamente; email institucional es indicio, no elegibilidad.

**Aviso autoritativo:** `student` resuelve el aviso vigente para onboarding estudiantil después del binding y antes de idempotencia o escritura. Ausencia, expiración, sustitución, manipulación o finalidad equivocada se resuelven igual que H03; solo se persiste la referencia devuelta por el servidor.

**Fallos:** backoff para provisioning/entrega; error terminal `FAILED`; verificación no completada dentro del TTL configurado `P7D` produce `EXPIRED`; mientras exista por retención, reenviar al mismo correo puede devolverlo a `EMAIL_PENDING`; todo resultado público evita enumeración.

**Eventos:** `StudentOnboardingSubmitted`, provisioning/continuation y `StudentProfileActivated`.

**Migraciones:** student profile/onboarding y campos estrictamente necesarios.

**Criterios:** un estudiante nuevo con aviso autoritativo coincidente completa verificación y credencial sin crear membership; una cuenta existente solo vincula el perfil después de autenticación; retries no duplican perfil ni cuenta; un aviso inválido no crea idempotencia derivada del body ni persiste PII.

**Pruebas:** cuenta nueva/existente, reautenticación, estados/expiración, no enumeración, idempotencia, todos los casos del aviso autoritativo, `429`/`Retry-After`, verificación, ausencia de tenant/membership, acceso de otro usuario, i18n y minimización de datos.

### I1-H07 — Declaración académica

**Actor y valor:** estudiante autenticado; declara universidad y titulación para usos posteriores.

**Propietario:** `student`; consulta catálogo mediante contrato público de `academicinstitution`.

**Estado final:** declaración versionada student-owned con institution ID opcional, snapshot del nombre mostrado y texto de institución/titulación proporcionado. Es personal, editable y `UNVERIFIED`.

**Contrato/UI:**

- `GET /api/v1/students/me/academic-declaration`;
- `PUT /api/v1/students/me/academic-declaration` con versión optimista;
- selector de universidad más “no encontrada”; titulación como texto; ES/EN.

**Invariantes:** solo propietario; catálogo no demuestra afiliación; correo/dominio no confirma elegibilidad; se conserva qué parte fue seleccionada, el snapshot histórico y cuál fue declarada libremente. Incremento 3 exige reconfirmación para la candidatura.

**Catálogo cambiante:** no se puede seleccionar de nuevo una institución despublicada. Una declaración existente la conserva con snapshot y estado `INSTITUTION_UNAVAILABLE`; el estudiante puede mantenerla históricamente o sustituirla. La lectura nunca falla solo porque el catálogo cambió.

**Errores:** institución no seleccionable, validación, concurrencia y resource not found no revelador.

**Eventos:** `AcademicDeclarationRecorded` con IDs mínimos, sin texto sensible en payload.

**Migraciones:** `student_academic_declaration`; ninguna tabla canónica de programas.

**Criterios:** guardar una selección publicada conserva ID+snapshot; “no encontrada” conserva texto; despublicar después no borra ni invalida la lectura histórica; cada actualización incrementa versión.

**Pruebas:** encontrada/no encontrada, institución despublicada antes/después de declarar, optimistic locking, estudiante A no lee/escribe declaración B, API/cliente/UI/i18n.

### Gate R1 — Cierre del incremento desplegable

No es una historia funcional ni acumula API/UI diferida. Verifica que empresa, estudiante y operación pueden completar y operar el recorrido construido en H01–H07.

**Incluye:**

- E2E de empresa y estudiante desde navegador;
- prueba E2E con dos empresas y aislamiento de lectura/escritura;
- recuperación de onboarding y outbox;
- observabilidad, dashboards/alertas mínimas y runbook;
- build limpio, migración desde cero y backup/restore smoke test;
- despliegue del manifiesto aprobado en AWS `staging`, health checks, smoke tests y rollback al manifiesto anterior;
- auditoría de dependencias, secretos, accesibilidad e i18n;
- actualización de ADR y documentación con decisiones realmente implementadas.

**Fuera:** cualquier funcionalidad del Incremento 2.

**Salida:** versión desplegada y validada en `staging` que no depende de una historia futura; ML-15 aprobado para habilitar registros reales en el entorno productivo objetivo. `Staging` permanece con datos sintéticos mientras las puertas de privacidad aplicables estén pendientes.

## 8. Estrategia de commits y revisión

- Un commit coherente por historia o subcambio técnico revisable.
- No empezar la historia siguiente con la anterior en rojo.
- Crear `main` desde el último commit revisado de `increment/01-company-identity-catalog`, establecerla como rama estable y predeterminada y registrar el SHA de origen.
- Proteger `main`: integración solo por pull request con checks obligatorios; push directo, force push y borrado deshabilitados.
- Mantener el trabajo posterior en ramas `increment/*` o `feature/*`; crear/configurar `main` es una acción administrativa explícita y no un efecto de OpenTofu ni de un workflow AWS.
- Antes de cada commit:

```bash
npm run check
git diff --check
git diff --stat
git diff
git status --short
```

- Cada entrega documenta comandos ejecutados, resultados, pruebas omitidas y riesgo residual.
- `push`, merge o publicación requieren autorización y remoto autenticado; nunca force push.

## 9. Definition of Done del Incremento 1

- Journeys empresa y estudiante completos en ES/EN.
- Toda etiqueta, validación, acción, estado y error visible procede de i18n; CI verifica paridad y ausencia de literales de presentación no permitidos.
- Empresa `SELF_DECLARED`; ninguna UI la presenta como jurídicamente verificada.
- País, locale y jurisdicción permanecen separados; añadir configuración de país/locale no modifica aggregates y no existe fallback jurídico.
- Universidad consultable sin registro ni workspace.
- Titulación declarada, no inventada como catálogo canónico.
- Aislamiento tenant y student-owned demostrado con pruebas negativas.
- OpenAPI, cliente y API sincronizados por historia.
- Migraciones reproducibles en PostgreSQL vacío.
- Tokens, idempotencia, outbox y auditoría sin secretos utilizables.
- Onboardings parciales recuperables y observables.
- Comprobación técnica de correo principal con `NO_MAIL_ROUTE` e `INDETERMINATE` recuperables y no bloqueantes; la cuenta nunca se activa sin consumir el enlace.
- Registro productivo bloqueado si ML-15 no está aprobado.
- Tests de dominio, aplicación, integración, contrato, frontend y E2E en verde.
- Release identificada por SHA/digest, desplegada en AWS `staging` mediante aprobación, con rollback y restauración de backup probados.
- ADR reflejan la implementación; repositorio sin secretos ni artefactos locales.

## 10. Estado de gates externos y decisiones abiertas

- `C0_CATALOG`: `CLOSED` por aprobación expresa del Product Owner el 2026-09-21 sobre el commit `e98e11655da7a8f37b6c26d180d6b7ca2d3e8e52`.
- `B0_COMPANY_EMAIL_POLICY`: el código y la lista de V1 ya fueron contrastados; falta revisar cobertura, aprobar/publicar la versión inicial y demostrar actualización, rollback, política determinista, MX principal, `INDETERMINATE` no bloqueante y tests sin DNS real antes de I1-H03.
- `P0_PRIVACY`: finalidad, datos, base jurídica, evidencia, derechos y retención ML-15 antes de I1-H03/I1-H06 con datos reales.
- `S0_PUBLIC_ENDPOINTS`: `CLOSED` por aprobación expresa del Product Owner el 2026-09-27 sobre el commit `fec3b2ed3a5afa04d1c079bda4f2d8981efd5920`; la [decisión](s0-public-endpoints.md) define la baseline y autoriza únicamente `searchAcademicInstitutions`. No autoriza endpoints de H03-H06.
- `E0_EMAIL`: proveedor, remitente, templates i18n, rol contractual, región/subencargados, retención/borrado, redacción, incident response y configuración operativa antes de I1-H04 con correo real.
- `CL0_CLOUD_STAGING`: permanece `PENDING`; debe alcanzar `READY_FOR_APPLICATION` con los controles de `cl0-cloud-staging-checklist.md` y solo pasa a `CLOSED` tras desplegar y verificar H05. No bloquea el cierre local de H01–H05.
- Verificación empresarial: se diseñará antes de `G1_PUBLICATION` en el Incremento 2.
- Catálogo canónico de titulaciones: fuera del Incremento 1.

## 11. Autorización de ejecución

Registro histórico de preparación del diseño (PO, 2026-11-08): integración E2 confirmada mediante `9409b77da81a715a4256c195f2c02bc0e04a4b9f` (PR #25); E1/E2 siguen `ACCEPTED` y H03 `IN_PROGRESS`. Solo preparar la [propuesta de diseño E3](i1-h03-e3-persistence-design.md), `PROPOSED / PENDING_REVIEW`, en `docs/i1-h03-e3-persistence-design` desde el incremento actualizado, registrar integración y conservar evidencia E2, validar enlaces/diff, commit/push y nueva Draft PR hacia el incremento, sin merge. Implementación E3 y posteriores `NOT_AUTHORIZED / NOT_STARTED`. Sin código, migraciones, fixture ejecutable, nuevas suites funcionales, políticas publicadas, cierre de gates ni AWS. B0/P0/E0 y entrada S0 de H03 pendientes; S0 cerrado solo para H02, CL0 `PENDING`, ADR-003/007 pendiente antes de E5. Textos/hash y decisiones del diseño siguen sujetos a revisión, sin materialización. CI, Trivy y Build OCI del nuevo SHA los verificará e informará el PO, sin espera ni supervisión del agente.

Registro histórico sustituido (aceptación E2 del 2026-11-07): E2 `ACCEPTED` por aprobación expresa del PO el 2026-11-07 sobre `7bd2fed1d06e9a45a041beeb59bb710018247a06`, con CI, Trivy y Build OCI verdes confirmados por el PO. Solo registrar aceptación documental en AGENTS.md, ambos planes, evidencia y cuerpo de la misma Draft PR #25, con commit y push en `feature/i1-h03-e2-company-onboarding-application`. E1 `ACCEPTED` e integrada; H03 `IN_PROGRESS`; E3 y posteriores `NOT_AUTHORIZED / NOT_STARTED`. Sin código, nuevas suites funcionales, cierre de gates, AWS ni merge. Las 466 pruebas por suite local y la revisión técnica son evidencia anterior distinta de la aprobación del PO; no se reejecutan ni se atribuyen al nuevo SHA documental. Los checks del nuevo SHA los verificará e informará el PO, sin espera ni supervisión del agente.

Registro histórico sustituido, tras la aprobación expresa del PO del 2026-11-02: [entrada local E1](i1-h03-execution-plan.md#31-decisiones-de-entrada-de-e1--decisiones-locales-aprobadas)
`APPROVED` sobre `b097d0aced1764e88149fa618e598d8891c6b6cf`. Solo registrar aprobación, actualizar ADR-001
(revisión 5, ICU4J 78.3, perfil/fronteras, dominio sin ICU), referencias y cuerpo de la
misma Draft PR #22 en la misma rama, validar enlaces/diff, commit/push. No incorporar
ICU4J a `pom.xml` ni implementar E1/posteriores; H03/E1 `NOT_STARTED / NOT_AUTHORIZED`.
B0/P0/E0/entrada S0 de H03 pendientes, cuotas H02 intactas y CL0 `PENDING`.
Concreción ADR-003/007 pendiente antes de E5. Sin código, políticas publicadas,
cambios funcionales H02, merge ni AWS. Checks a cargo del PO sin espera/supervisión del agente.
Se conservan H02 integrada por `f387f260acc0b32ed8a85373cf12d45476371ebe`, plan H03
aprobado sobre `27b404c56b0d918e69c20b0319c6cc29daa92b89` e integrado por PR #21 /
`b398694bf1a68b65c674efa579b9c468a207c464`. Los puntos siguientes conservan la secuencia histórica.

La revisión 7 conserva resueltos BF-01 a BF-04, acepta ADR-009 revisión 3, ADR-011 revisión 1 y ADR-012 revisión 1, y mantiene `D0_DECISIONS` cerrado. Tras la aceptación documental de H01:

- I1-H01 está `DONE / ACCEPTED` y no debe volver a implementarse;
- `S0_PUBLIC_ENDPOINTS` está `CLOSED` por aprobación expresa del Product Owner el 2026-09-27 sobre el commit `fec3b2ed3a5afa04d1c079bda4f2d8981efd5920`;
- I1-H02 está `DONE / ACCEPTED`; E1 está `ACCEPTED` por el Product Owner desde el 2026-10-17 sobre el commit funcional `ff7567a3bed1cd4465925f983f58fcaf09c7c1f1`, E2 está `ACCEPTED` desde la misma fecha sobre el commit funcional `da90f183b6d41ca7ef152eb8004637839a206638` e integrado mediante `51e2fdf47841cce78a30a0189c3da3e3feff0c5c`, y E3 está `ACCEPTED` desde el 2026-10-18 sobre el commit funcional `56e2949523f6e4a6dedf76ac448d2cf60263e7d1` e integrado mediante `1549a4be80c87a1f7639a05ae66cda93efd10f3e`;
- E4 está `ACCEPTED` por aprobación expresa del Product Owner el 2026-10-22 sobre `700ac21de60748dce3365ba9209288e8b5108926` en `feature/i1-h02-e4-catalog-import`, integrada mediante `9d128cc3df8c2a90177b1f18cea47708d8abfc03` por confirmación del Product Owner del 2026-10-22; E5A está `ACCEPTED` por aprobación expresa del Product Owner el 2026-10-23 sobre `6cc21e6c034b9c32db3f22ebb8b977f4250614cd`; E5B está `ACCEPTED` por aprobación expresa del Product Owner el 2026-10-23 sobre `53d15ffb779d2b8e2a6680cba0388bddd3cebd30`; E5C está `ACCEPTED` por aprobación expresa del Product Owner el 2026-10-23 sobre `8a0a46a293b9b2d9482e92c05161f8b7b57b04e2`; E6 a E9 están aceptadas según los registros anteriores; H03 y posteriores no están autorizadas;
- la aprobación S0 autoriza únicamente `searchAcademicInstitutions`; no autoriza endpoints de I1-H03 a I1-H06, que requieren entradas de política propias revisadas y aprobadas;
- I1-H03 a I1-H06 permanecen bloqueadas por los gates y predecesoras indicados en la matriz;
- I1-H07 permanece bloqueada por sus predecesoras;
- `CL0_CLOUD_STAGING` permanece `PENDING`, no se declara `staging` desplegado y ninguna mutación AWS se ejecuta sin autorización explícita;
- aceptar el plan no aprueba ML-15, entradas de rate limiting distintas de la que pueda aprobarse expresamente para H02, proveedor de correo ni verificación empresarial;
- ninguna historia puede omitir sus pruebas de conformidad por el hecho de que su ADR esté aceptado.
