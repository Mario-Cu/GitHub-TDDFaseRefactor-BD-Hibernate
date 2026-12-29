# Train and bus ticketing, built test-first

[![CI](https://github.com/Mario-Cu/GitHub-TDDFaseRefactor-BD-Hibernate/actions/workflows/ci.yml/badge.svg)](https://github.com/Mario-Cu/GitHub-TDDFaseRefactor-BD-Hibernate/actions/workflows/ci.yml)

A Java library that sells, reserves and refunds train and bus tickets. We built it in three stages with test-driven development: first the tests, then the code that makes them pass, and finally a refactor that added a real database with Hibernate.

It has no user interface. What it shows is the process and the tests: **214 tests, 98.4% line coverage and 98.6% branch coverage**, all run with one command.

```bash
mvn verify
```

You need JDK 17 or later and Maven. The tests use an in-memory database, so there is nothing else to install or start. The coverage report is written to `target/site/jacoco/index.html`.

## What it does

- **Trips:** add, update, remove and search by date. Each trip is by train (up to 250 seats) or bus (up to 50).
- **Tickets:** buy or refund several at once under a single booking code. Buying checks that there are enough free seats.
- **Reservations:** hold tickets and cancel them. The in-memory version can also turn them into a purchase, and only accepts them while at least half the seats are free.
- **Users:** identified by their NIF, the Spanish tax ID, including its check letter.
- **Prices:** the total for a user, with 10% off train tickets.

## From red to green to refactor

| Stage | What we did | Tests | Result |
|---|---|---:|---|
| **Red**, October to November 2023 | Wrote the tests against empty methods | 88 | 88 fail, as they should |
| **Green**, November 2023 | Implemented the rules, and tested the persistence service with mocks | 144 | 144 pass |
| **Refactor**, December 2023 | Added Hibernate, tested against a real database, and cleaned up the design | 213 | 213 pass |

We took these numbers by running the tests of each stage again. The first two stages lived in separate repositories. One more test was added in 2026, along with a fix to the search by date.

Three refactorings from Martin Fowler's catalogue shaped the final design:

- **Introduce Parameter Object:** date, time, seats and duration moved out of the `Recorrido` constructor into `InfoRecorrido`.
- **Extract Method:** the long validation in that constructor became its own method.
- **Replace Magic Number with Symbolic Constant:** the train discount in `Sistema` got a name.

## How it is organised

The code is in Spanish: *recorrido* is a trip, *billete* a ticket, *usuario* a user and *sistema* the system.

The business rules exist in three versions, one for each way of testing them:

```mermaid
flowchart TB
    S["<b>Sistema</b><br/>keeps everything in memory"]
    SP["<b>SistemaPersistencia</b><br/>tested with EasyMock"]
    SPI["<b>SistemaPersistenciaSinAislamiento</b><br/>tested with a database"]
    I["<b>IDatabaseManager</b><br/>interface"]
    D["<b>DataBaseManager</b><br/>Hibernate"]
    H[("HSQLDB")]

    SP --> I
    SPI --> I
    D -. implements .-> I
    D --> H
```

Hibernate maps the domain to four tables:

```mermaid
erDiagram
    RECORRIDO ||--|| INFORECORRIDO : "has schedule and seats"
    RECORRIDO ||--o{ BILLETE : "is sold as"
    USUARIO ||--o{ BILLETE : "holds"

    RECORRIDO {
        string id PK
        string origen "origin"
        string destino "destination"
        string medioTransporte "train or bus"
        float precio "price"
    }
    INFORECORRIDO {
        string recorrido_id PK, FK
        date fecha "date"
        time hora "time"
        int plazasDisponibles "free seats"
        int plazasTotales "total seats"
        int minutos "duration"
    }
    BILLETE {
        string localizador PK "booking code"
        int numeroBillete PK "ticket number"
        string estado "bought or reserved"
        string ID_RECORRIDO FK
        string NIF_USUARIO FK
    }
    USUARIO {
        string nif PK "tax ID"
        string nombre "name"
    }
```

## Test results

This is the output of `mvn verify`, shortened to the test lines:

```text
Tests run: 50, Failures: 0, Errors: 0, Skipped: 0 -- SistemaTest
Tests run: 12, Failures: 0, Errors: 0, Skipped: 0 -- BilleteTest
Tests run: 35, Failures: 0, Errors: 0, Skipped: 0 -- DataBaseManagerTest
Tests run: 28, Failures: 0, Errors: 0, Skipped: 0 -- RecorridoTest
Tests run: 31, Failures: 0, Errors: 0, Skipped: 0 -- SistemaPersistenciaSinAislamientoTest
Tests run: 16, Failures: 0, Errors: 0, Skipped: 0 -- UsuarioTest
Tests run:  9, Failures: 0, Errors: 0, Skipped: 0 -- InfoRecorridoTest
Tests run:  2, Failures: 0, Errors: 0, Skipped: 0 -- BilleteIdTest
Tests run: 31, Failures: 0, Errors: 0, Skipped: 0 -- SistemaPersistenciaTest

Tests run: 214, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

| Class | Lines covered | Branches covered |
|---|---:|---:|
| `Sistema` | 181 of 181 | 120 of 120 |
| `DataBaseManager` | 174 of 174 | 50 of 50 |
| `SistemaPersistenciaSinAislamiento` | 72 of 72 | 34 of 34 |
| `SistemaPersistencia` | 63 of 63 | 36 of 36 |
| `Recorrido` | 65 of 66 | 54 of 54 |
| `Usuario` | 43 of 45 | 23 of 24 |
| `InfoRecorrido` | 34 of 36 | 11 of 12 |
| `Billete` | 29 of 31 | 17 of 18 |
| `BilleteId` | 14 of 16 | 4 of 6 |
| `HibernateUtil` | 6 of 8 | none |
| `EstadoBillete` | 3 of 3 | none |
| **Total** | **684 of 695 (98.4%)** | **349 of 354 (98.6%)** |

### What the mocks did not catch

`SistemaPersistencia` passes all 31 of its tests with a mocked database. Connect it to a real one, buy three tickets at once, and it fails: it saves the same ticket three times, and the primary key rejects the second. `SistemaPersistenciaSinAislamiento`, the version tested against the database, numbers each ticket and works.

## Known limits

- The two versions that use the database check the free seats but do not update them after a sale.
- In those versions, a refund removes every ticket under the booking code, whatever number you ask for.
- Outside the tests, `src/main/resources/hibernate.cfg.xml` expects an HSQLDB server on `localhost:8000`, and you need to add the HSQLDB driver yourself.

## Authors

[Mario Cobreros del Caz](https://github.com/Mario-Cu) and Mario Danov Ivanov, for the Software Development Technologies course at the University of Valladolid, 2023–2024.
