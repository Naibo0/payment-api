# Payment API (Spring Boot & PostgreSQL)

Ein revisionssicheres REST-Backend für Kontoverwaltung und 
Zahlungsabwicklung mit Fokus auf Datenintegrität, 
Transaktionssicherheit (ACID) und Nebenläufigkeitskontrolle.

## Architektur & Kernkonzepte
- **3-Schichten-Architektur:** Strikte Trennung zwischen
`Controller`(REST/HTTP & Bean Validation), 
`Service`(Geschäftslogik) und `Repository`(Spring Data JPA).
- **Währungsmodell:** Alle Beträge werden rundungsfrei in 
Cent (`BIGINIT`/ `Long`) gespeichert, `payment_transactions` 
dient als unveränderliches Buchungsjournal(*Ledger*).
- **ACID-Transaktionen(`@Transactional`):** Abbuchung vom
Kontostand und Schreiben des Buchungsbelegs laufen atomar
in einer Datenbank-Transaktion.
- **Optimistic Locking(`@Version`):** Verhindert *Lost 
Updates* bei parallelen Abbuchungen ohne Tabellensperren
und liefert bei Konflikt HTTP `409 Conflict`.
- **Performance & Skalierung:** Seitenweise Auslieferung 
von Kontoasuzügen (`Pageable` / `LIMIT` & `OFFSET`)
unterstützt durch einen zusammengesetzten B-Tree-Index 
`(account_id, created_at DESC)`.
- **Test-Pyramide:** Isolierte Unit-Tests (JUnit 5 
& Mockito) sowie vollstädnige Integrationstests 
(`@SpringBootTest`, `MockMvc` & Multi-Threading-
Concurrency-Test gegen PostgreSQL).

## Tech-Stack
- Java 21+ & Spring Boot 4.1.2 (Web, Data JPA, Validation)
- PostgreSQL 16 (Docker Compose)
- Maven, JUnit 5, Mockito, MockMvc

## Lokal starten
1. **Datenbank starten:**
  ```bash
  docker compose up -d
  ```
2. **Test ausführen (Unit-&Integrationsstest):**
 ```bash
  ./mvnw test
  ```
3. **Anwendung starten:**
 ```bash
  ./mvnw spring-boot:run
  ```

## API-Endpunkte (v1)
- `POST /api/v1/accounts` - Neues Konto anlegen(`201 Created`)
- `GET /api/v1/accounts/{id}` - Kontodaten abrufen(`200 OK`/`404 Not Found`)
- `POST /api/v1/accounts/{id}/payments` - Zahlung abbuchen
  (`200 OK`/`400 Bad Request` / `409 Conflict`)
- `GET /api/v1/accounts/{id}/transactions?page=0&size=10` - Paginiert
Kontoauszug (`200 OK`)


