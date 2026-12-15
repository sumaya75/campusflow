# Änderungen für die Windows-Version (CampusFlow, Gruppe Erle)

Stand: 20.10.2026. Ausgangsbasis ist `campusflowErle.zip` aus `Gruppe_Erle_CampusFlow`.
Fachlogik, Architektur und API sind **unverändert**.

## Bestandsaufnahme

| Aspekt | Befund |
|---|---|
| Sprache / Framework | Java 17, Spring Boot 3.3.0 (`spring-boot-starter-web`) |
| Build | Maven über Maven Wrapper 3.3.4 (`mvnw` / `mvnw.cmd`, lädt Maven 3.9.16) |
| Datenhaltung | In-Memory-Repositories, keine Datenbank |
| Weitere Dienste | keine (kein Docker, kein Broker; Facility-Adapter und Bestätigungsversand loggen nur) |
| Frontend | statisches HTML/JS in `src/main/resources/static`, wird vom Backend ausgeliefert |
| Port | 8080, API unter `/api/v1` |
| Secrets / Konfiguration | keine; nur Demo-Nutzer im Code |

**Fazit:** Der Code war bereits weitgehend plattformneutral. `mvnw.cmd` ist vorhanden und hat korrekte CRLF-Zeilenenden, der Browser-Start berücksichtigt Windows, im Java-Code gibt es keine hartkodierten Pfade.
Die Hürden für Studierende lagen bei Einrichtung, Start und Fehlersuche.

## Änderungen

| # | Datei | Änderung | Grund |
|---|---|---|---|
| 1 | *(ganzes Projekt)* | `__MACOSX/`, `.DS_Store`, `._*` entfernt | macOS-Artefakte, unter Windows verwirrend und nutzlos |
| 2 | `target/` | gelöscht | veralteter Build vom Mac; wird beim Start neu erzeugt (stand ohnehin in `.gitignore`) |
| 3 | `start.bat` *(neu)* | Ein-Klick-Start: prüft Java ≥ 17 (inkl. kaputtem `JAVA_HOME`) und ob der Port frei ist, startet `mvnw.cmd spring-boot:run`; verständliche deutsche Fehlermeldungen mit Download-Link; optionaler Port als Parameter (`start.bat 8081`) | Studierende ohne Vorkenntnisse sollen per Doppelklick starten können |
| 4 | `stop.bat` *(neu)* | beendet den Java-Prozess auf dem Port; beendet **nur** Java-Prozesse | falls das Konsolenfenster verloren ging |
| 5 | `test.bat` *(neu)* | führt `mvnw.cmd test` aus | JUnit-Tests per Doppelklick |
| 6 | `src/main/resources/application.properties` | `server.port=${PORT:8080}` | Port ohne Codeänderung umstellbar, wenn 8080 belegt ist |
| 7 | `src/main/java/de/campusflow/CampusFlowAnwendung.java` | Browser-URL nutzt den tatsächlichen Port (`local.server.port`) statt fest 8080 | sonst öffnet sich bei anderem Port die falsche Seite |
| 8 | `.gitattributes` | um `* text=auto`, `*.bat`/`*.ps1` → CRLF, `*.sh` → LF, Binärdateien ergänzt | Batch-Dateien funktionieren unter Windows nur zuverlässig mit CRLF, auch nach einem Git-Checkout auf dem Mac |
| 9 | `README.md` | Technologieangaben korrigiert (vorher „Java 21 / Spring Boot 4.1.1“, laut `pom.xml` tatsächlich Java 17 / Spring Boot 3.3.0); Abschnitt „Starten“ ergänzt | Angaben stimmten nicht mit dem Projekt überein |
| 10 | `README-Windows.md` *(neu)* | Schritt-für-Schritt-Anleitung, Smoke-Test, Fehlertabelle | für Studierende |

## Bewusst nicht gemacht

- **Keine `.env.example`:** Die Anwendung hat außer dem Port keine Konfiguration und keine Secrets. Der Port lässt sich über `start.bat 8081` oder die Umgebungsvariable `PORT` setzen.
- **Kein Docker:** Das hätte den Aufwand für Studierende erhöht (Docker Desktop, WSL2, Virtualisierung im BIOS), ohne Nutzen für eine reine Java-App ohne Datenbank.
- **Keine Änderung an Java-/Spring-Version**, keine Änderung an Fachlogik, Frontend-Logik oder API.

## Getestet / nicht getestet

- Statische Prüfung aller Dateien auf Windows-Probleme: Pfade, Shell-Befehle, Zeilenenden, Groß-/Kleinschreibung, Prozessaufrufe.
- Batch-Dateien: reines ASCII, CRLF-Zeilenenden, keine Klammerprobleme bei Pfaden wie `C:\Program Files (x86)`; Port-Prüfung über PowerShell `Get-NetTCPConnection`, damit sie auch unter **deutschem** Windows funktioniert (`netstat` zeigt dort „ABHÖREN“ statt „LISTENING“).
- **Nicht** in der Erstellungsumgebung kompiliert und ausgeführt (dort war Maven Central nicht erreichbar). Die einzige Java-Änderung (#7) ist zwei Zeilen lang und nutzt Standard-API von Spring Boot (`ApplicationReadyEvent#getApplicationContext()`).
  → **Vor der Verteilung einmal `start.bat` auf einem Windows-Rechner ausführen.**
