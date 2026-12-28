# CampusFlow

CampusFlow ist eine Anwendung zur Verwaltung und Buchung von Campus-Räumen.

## Technologien

- Java 17 (oder neuer)
- Spring Boot 3.3.0
- Maven
- PostgreSQL
- Spring Data JPA
- GitHub

## Starten

- Windows: Doppelklick auf `start.bat` (Details in `README-Windows.md`)
- macOS/Linux: `./mvnw spring-boot:run`

Danach im Browser: http://localhost:8080

Beim ersten Start werden die fünf Demo-Räume in PostgreSQL angelegt. Bereits vorhandene Räume mit diesen IDs werden nicht überschrieben; dadurch entstehen bei Neustarts keine Duplikate. Wenn das Backend erreichbar ist, wechselt die Oberfläche automatisch in den Live-Modus und zeigt die gespeicherten Räume an.

## Rollen und Berechtigungen

- **ADMIN:** Räume anlegen, bearbeiten, sperren und entsperren sowie Rollen verwalten. Das Löschen von Räumen ist nicht erlaubt (SP-92).
- **DOZENT:** Räume ansehen und buchen sowie eigene Buchungen ändern und stornieren.
- **STUDENT:** Räume ansehen und buchen sowie eigene Buchungen ändern und stornieren.

## Repository

https://github.com/sumaya75/campusflow

## Team – Nordlicht Software

- Audrey Stephanie Tassi Yamejeu
- Najiba Sulaimankhel
- Sumaya Mohamed
