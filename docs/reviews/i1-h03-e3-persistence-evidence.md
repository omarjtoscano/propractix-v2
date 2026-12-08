# I1-H03 E3 — Evidencia local de persistencia del alta empresarial

## Aceptación funcional del Product Owner — 8 de diciembre de 2026

El Product Owner acepta I1-H03 E3 el 2026-12-08 sobre `e3ac8f47dd3af7c5ed79985d173403d71395f2c9` y confirma CI, Trivy y Build OCI en verde para ese SHA funcional. E1, E2 y E3 `ACCEPTED`. H03 `IN_PROGRESS`. E4 y posteriores `NOT_AUTHORIZED / NOT_STARTED`. `CL0_CLOUD_STAGING` sigue `PENDING`. B0, P0, E0 y la entrada S0 de H03 siguen pendientes. El PO verificará de nuevo los checks sobre el commit documental antes de fusionar la [Draft PR #27](https://github.com/omarjtoscano/propractix-v2/pull/27).

La revisión técnica asistida por Codex en este chat identificó cuatro hallazgos sobre `5d625bb` y aportó las correcciones y las pruebas descritas abajo. La ejecución local reportó 508 pruebas por suite con 0 fallos, 0 errores y 1 benchmark BCrypt omitido. La aceptación y la confirmación de los checks remotos corresponden al PO. [Diseño y matriz aprobados](../plans/i1-h03-e3-persistence-design.md)


## Correcciones de la revisión de `5d625bb` — 8 de diciembre de 2026

| Hallazgo | Prueba discriminante |
|---|---|
| Acuse perdido durante la preparación o la escritura (P3-16) | Dos invocaciones del servicio de alta pierden el acuse JDBC tras el commit real de la primera lectura (claves) o de la segunda (coincidencia fiscal). Ambas devuelven `TemporarilyUnavailable`, con el número esperado de commits, cero filas y sin entrar en el puerto de escritura. En el caso de escritura se pierde el acuse después de actualizar el epoch. El resultado es `OutcomeUncertain` y una conexión independiente observa un único incremento. |
| Retirada de la clave de cifrado (P3-08) | Se interrumpe el recifrado tras la empresa y se reconstruyen los adapters. La retirada falla mientras el alta depende de v1. Otras dos variantes dejan un único campo bajo v1, el nombre comercial de la empresa o el correo del alta. La verificación autentica todos los campos cifrados presentes con el conjunto de claves restante. Al terminar el recifrado por CAS, se obtiene el conjunto sin v1 y se releen ambas entidades. La comprobación se limita a la base local aislada, con los escritores anteriores detenidos y sin copias externas en este ensayo. |
| Restauración del agregado (P3-04) | El dominio restaura snapshots producidos por sus transiciones, incluido un fallo justo antes de caducar y una expiración en el límite. Se rechazan `IDENTITY_PENDING` en versión 0, un `FAILED` en el vencimiento o después, y un `EXPIRED` prematuro. La prueba del repositorio relee primero el alta válida y luego rechaza las dos incoherencias reproducidas por el PO en filas PostgreSQL. La restauración solo recibe datos admitidos. |
| Plazo del dataset (P3-15) | La prueba de restauración conserva el vencimiento individual y purga la fila expirada. Una segunda prueba aplica el plazo desde el inicio del dataset. A P7D menos un microsegundo observa el alta más reciente, la copia restaurada, el dump y los ficheros de claves. Exactamente en P7D comprueba su eliminación antes de salir del bloque. El cierre incondicional del ensayo vuelve a ejecutar la limpieza aunque falle una aserción. |

Validación local del árbol corregido con OpenJDK 21.0.13.1 y PostgreSQL 16.16. `npm run server:test` contabilizó 508 pruebas, 0 fallos, 0 errores y 1 benchmark BCrypt omitido. La ejecución completa de `npm run server:verify` pasó con los mismos recuentos tras reintentos por colisiones de puertos de Docker rootless. La suite contiene 35 casos de persistencia E3 y 1 de actualización desde H02. ArchUnit pasó sus 18 comprobaciones en una ejecución específica y `git diff --check` pasó en el árbol de trabajo y en el índice.

El SHA-256 del diff funcional de esta corrección es `f3860095324b52cb00bc06e232d0da531f110c3524a0e0c22d4d689b35ffbaad`, reproducible con `git diff --binary --full-index --no-renames 5d625bb e3ac8f47dd3af7c5ed79985d173403d71395f2c9 -- server | sha256sum`.

[Pruebas PostgreSQL](../../server/src/test/java/com/propractix/organization/adapter/out/persistence/CompanyPersistenceTest.java) · [Pruebas de restauración del dominio](../../server/src/test/java/com/propractix/organization/domain/model/CompanyOnboardingTest.java)

## Ejecución inicial sobre `5d625bb`


OpenJDK 21.0.13.1, Maven Wrapper 3.9.16, Docker local y Testcontainers con PostgreSQL 16.16. V3 crea las cinco tablas de organización. V4 crea las dos tablas de avisos de compliance. Flyway deja estas tablas vacías. Los repositorios de E3 solo se componen en el ensayo local. El submit durable con outbox y auditoría corresponde a E4.

La fixture está en los recursos de prueba. El cargador exige los 3008 bytes canónicos de la versión `2026-11-02.1` y verifica la huella SHA-256 `968411cdab71a3de77b0195ab00e64612a59f7a7e053cc3fa98a1014c9c81824`. El resolvedor vuelve a calcularla con los dos textos que ha leído de PostgreSQL. [Fixture bilingüe](../../server/src/test/resources/compliance/local-synthetic-company-onboarding.json)

| Validación local | Resultado |
|---|---|
| `npm run infra:up` | PostgreSQL y Mailpit saludables. Las pruebas usan bases aisladas de Testcontainers. |
| `npm run server:test` | 496 pruebas contabilizadas, 0 fallos, 0 errores y 1 benchmark BCrypt omitido. |
| `npm run server:verify` | 496 pruebas contabilizadas, 0 fallos, 0 errores y el mismo benchmark omitido. JAR generado y revisado, con la fixture y el cargador excluidos. |
| ArchUnit | 18 comprobaciones superadas en `ArchitectureRulesTest` y `ArchitectureViolationDetectionTest`, incluidas 15 reglas declarativas. |
| Compatibilidad del servidor H02 anterior | 1 prueba de publicación y consulta paginada superada con el servidor de `f387f260acc0b32ed8a85373cf12d45476371ebe` sobre V4. |
| `git diff --check` y revisión del índice | Correctos. Las migraciones V1/V2 coinciden con la base. |

El contenido funcional inicial se identifica con `git diff --binary --full-index --no-renames c8ae00a 5d625bb -- server | sha256sum`. SHA-256 del diff validado: `5c78669d8160afb9d9f3c9df3241ccff9c05b21413efe935319283b5e346e90c`.

## Matriz P3 de la ejecución inicial

Cada suite ejecutó 29 casos de repositorio y 1 de actualización de esquema. Los métodos de integración incluyen el identificador P3 en su nombre. P3-01 también se comprueba al inicializar la base vacía. [Pruebas de repositorios](../../server/src/test/java/com/propractix/organization/adapter/out/persistence/CompanyPersistenceTest.java) · [Prueba de actualización](../../server/src/test/java/com/propractix/organization/adapter/out/persistence/CompanySchemaUpgradeTest.java)

| Caso | Comprobación y resultado observado |
|---|---|
| P3-01 | PostgreSQL informa versión mayor 16. Flyway aplica cuatro migraciones desde cero, valida el historial y Hibernate valida el mapeo. El catálogo de avisos arranca vacío. |
| P3-02 | Sobre V1/V2 se insertan una importación, una institución y un bucket. Flyway aplica V3/V4. Tras reiniciar PostgreSQL se conservan los checksums, la institución publicada y el contador. Una segunda migración aplica cero cambios. |
| P3-03 | Un trigger falla en la segunda huella tanto de un alta como de una empresa. Tras el rollback quedan cero filas de la entidad y del índice correspondiente. El smoke histórico descrito abajo verifica el rollback de aplicación. |
| P3-04 | La relectura conserva perfil, nombre comercial opcional, preferencia explícita o ausente, idioma inicial, correo con mayúsculas/puntos/`+`, política, tiempos, versión y aviso. El cambio del mapa país→idioma solo afecta a la nueva alta. |
| P3-05 | Un alta pre-tenant es visible por ID al proceso y queda oculta para A y B. Tras asociarla, B obtiene vacío en lectura, conflicto al escribir y únicamente sus propios IDs al paginar. |
| P3-06 | Dos transacciones con la misma versión producen una escritura y un conflicto. La versión de agregado 2 se relee con versión técnica inicial 0. La carrera de recifrado y purga termina con cero huellas y sin PII recuperable. |
| P3-07 | Se inspeccionan los campos en PostgreSQL con marcadores sintéticos. Se comprueba descifrado autorizado, nonce nuevo y rechazo al alterar bytes o cambiar fila, campo, tabla o entorno. |
| P3-08 | Se recifran empresa y alta por CAS. Con la clave nueva se releen los perfiles y las mismas huellas. Se rechazan la versión técnica obsoleta, la lectura sin clave antigua y la escritura sin la clave activa. |
| P3-09 / P3-10 / P3-12 | Barreras entre transacciones reales prueban unicidad con v1, durante el solapamiento v1/v2 y después de retirar v1. Un duplicado antiguo se detecta incluso sin v2. Dos creadores concurrentes obtienen una empresa y un resultado de revisión. El backfill es reanudable. La retirada por lotes termina en cero filas retiradas. |
| P3-11 | Una huella faltante bloquea la promoción. Una divergencia o colisión de índice con otra empresa aborta el backfill y la retirada. Se comprueban los conteos de empresas y las versiones conservadas. |
| **P3-11a** | Un escritor conserva el lote de epoch 1 mientras otra transacción confirma epoch 2. Al reanudar, lookup, inserción y asociación rechazan el lote original. Los conteos y el tenant de origen lo confirman. Solo una nueva preparación persiste ambas versiones. También se ensayan lista incompleta, igual lista en otro epoch y rotación bloqueada por un escritor con `FOR SHARE`. |
| P3-13 | La resolución comprueba ambos textos y metadatos. Catorce variantes ejercitan ausencia, vigencia, estado, finalidad, ámbito, jurisdicción, ambigüedad, bytes, locale y referencia cliente. Cada rechazo deja cero escrituras personales. |
| **P3-13a** | Se descifra con el contexto del alta y se recalcula un lote para ambas claves. Se rechazan el envelope de origen como preparación transitoria y la versión de fila obsoleta. La empresa obtiene otro ciphertext y el mismo perfil e idioma. Suspender el aviso en compliance conserva la evidencia original del alta. |
| P3-14 | El límite P7D se ensaya antes, exactamente en el borde y después. Se rechaza una asociación que caduca con la transacción abierta. La expiración y purga repetidas son idempotentes. Se prueban FAILED, EXPIRED y un snapshot sintético READY. La otra alta y la empresa asociada sobreviven. |
| P3-15 | Se restaura un `pg_dump` en una base privada conservando el plazo original. La purga elimina las huellas del alta vencida. El bloque de limpieza final descarta la copia completa, incluida otra solicitud individualmente vigente. Esta ejecución inicial no distinguía el plazo del dataset de la limpieza final. Se comprueban la ausencia de la base restaurada, del dump y de los ficheros temporales de claves. La inspección final de Docker registró cero contenedores Testcontainers restantes. |
| P3-16 | Se pierde el acuse después de un commit real. El repositorio devuelve incertidumbre. Se observa un solo intento y una única actualización confirmada en PostgreSQL. La prueba cubre la frontera de repositorio de E3. |

## Rollback de aplicación y limpieza

En una copia temporal de H02 se conservó el código de producción de `f387f260acc0b32ed8a85373cf12d45476371ebe`. En el arranque de Testcontainers se aplicaron V1–V4 desde un directorio externo y se validaron. Luego arrancó la aplicación histórica con sus recursos V1/V2. Flyway informó de que la base estaba en V4 y de que la última versión conocida por esa aplicación era V2. La prueba `AcademicInstitutionRestIntegrationTest#defaultPagesHaveNoGapsAndCanChangePageSizeWithoutChangingTheQuery` publicó el catálogo sintético y recuperó 55 IDs únicos en dos páginas.

El primer intento de las suites dentro del sandbox carecía de acceso al socket Docker. El primer arranque de la copia histórica también detectó que faltaba su política de rate limiting. Durante una ejecución de `server:verify`, Docker rootless encontró dos puertos locales ocupados al arrancar los contenedores auxiliares de SSH y PostgreSQL. Surefire registró cinco errores de infraestructura en dos clases de H02. Se repitió la suite completa. Los resultados de la tabla proceden de las ejecuciones posteriores con Docker y con la política original de H02.

El harness genera claves aleatorias por caso y destruye los ficheros al terminar. El aviso y sus textos se cargan exclusivamente en las bases efímeras. El ensayo de restauración usa tiempo acelerado para el plazo P7D. Mailpit queda fuera del recorrido de alta de E3. Tras el ensayo se detuvieron los dos servicios Compose que estaban parados al inicio y se eliminó la copia temporal de H02.
