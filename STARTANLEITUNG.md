# STARTANLEITUNG – CampusFlow unter Windows

Diese Anleitung führt Schritt für Schritt von der Datei `campusflow-windows.zip` bis zur laufenden Anwendung.
Sie gilt für Windows 10 und 11 und setzt keine Vorkenntnisse voraus.

CampusFlow ist eine Spring-Boot-Anwendung (Java). Backend und Weboberfläche starten zusammen.
Alle Räume, Buchungen, Sperrzeiten und Nutzer werden dauerhaft in einer lokalen **PostgreSQL**-Datenbank gespeichert
(Entscheidung: Confluence-Seite „Datenbankentscheidung“, Umsetzung: SP-95).

**Inhalt**

1. Voraussetzungen
2. Projekt entpacken
3. Datenbank einrichten (Datenbankbenutzer, Datenbank, Schema)
4. Verbindungsdaten hinterlegen (ohne persönliche Zugangsdaten im Projekt)
5. Starten
6. Datenbankverbindung prüfen
7. Wo die Daten gespeichert sind
8. Beenden
9. Testdatenbank sicher zurücksetzen
10. Probleme

---

## 1. Voraussetzungen

| Was | Version | Woher |
|---|---|---|
| Java JDK | **17 oder neuer** (empfohlen: 21) | https://adoptium.net/de/temurin/releases/ |
| PostgreSQL | **14 oder neuer**, lokal auf Port **5432** | https://www.postgresql.org/download/windows/ |
| Internetverbindung | nur beim **ersten** Start | lädt Maven und Bibliotheken (ca. 100 MB) |
| Browser | aktuell (Edge, Chrome, Firefox) | meist vorhanden |

Maven muss **nicht** installiert werden, das Projekt bringt den Maven Wrapper (`mvnw.cmd`) mit.
Docker und Node.js sind nicht nötig.

### Java installieren (einmalig)

1. https://adoptium.net/de/temurin/releases/ öffnen.
2. Auswählen: **Windows**, **x64**, **JDK**, Version **21**, dann die **.msi**-Datei herunterladen.
3. Installer ausführen. Bei „Custom Setup“ **Add to PATH** und **Set JAVA_HOME variable** auf
   „Will be installed on local hard drive“ stellen.
4. Prüfen: eine **neue** Eingabeaufforderung öffnen (Windows-Taste, `cmd` eingeben) und eintippen:
   ```
   java -version
   ```
   Die Ausgabe beginnt etwa mit `openjdk version "21.0.x"`.

### PostgreSQL installieren (einmalig)

1. Installer von https://www.postgresql.org/download/windows/ herunterladen und ausführen.
2. Alle Komponenten ausgewählt lassen (wichtig: **PostgreSQL Server** und **Command Line Tools**).
3. Für den Administrator `postgres` ein Passwort festlegen und **merken**.
4. Port **5432** beibehalten. „Stack Builder“ am Ende kann abgewählt werden.

---

## 2. Projekt entpacken

1. `campusflow-windows.zip` **vollständig entpacken**: Rechtsklick, dann „Alle extrahieren…“.
   Nicht direkt aus dem ZIP heraus starten.
2. Am besten in einen kurzen Pfad **ohne Leerzeichen und Umlaute**, z. B. `C:\dev\campusflow`.

---

## 3. Datenbank einrichten

CampusFlow arbeitet mit einem **eigenen Datenbankbenutzer** `campusflow` und einer **eigenen Datenbank** `campusflow`.
Der Administrator `postgres` wird nur für diese Einrichtung gebraucht, nicht für den Betrieb.

1. Im Startmenü **„SQL Shell (psql)“** öffnen.
2. Server, Datenbank, Port mit **Enter** bestätigen, Benutzer `postgres`, dann das Installationspasswort eingeben.
3. Datenbankbenutzer und Datenbank anlegen. `\password` fragt nach einem Passwort, das du selbst wählst:
   ```
   CREATE ROLE campusflow LOGIN;
   \password campusflow
   CREATE DATABASE campusflow OWNER campusflow;
   \q
   ```
   Gibt es Rolle oder Datenbank schon, nicht erneut anlegen. Das Passwort lässt sich mit `\password campusflow` neu setzen.

**Wenn die Datenbank `campusflow` schon existiert** (z. B. früher als `postgres` angelegt), gehört sie oft `postgres`.
Dann fehlen dem Benutzer `campusflow` die Rechte. Prüfen in psql (als `postgres`):
```
\l campusflow
```
Steht in der Spalte **Owner** (Eigentümer) `postgres`, den Eigentümer ändern:
```
ALTER DATABASE campusflow OWNER TO campusflow;
\c campusflow
DO $$ DECLARE t record; BEGIN
  FOR t IN SELECT tablename FROM pg_tables WHERE schemaname = 'public' LOOP
    EXECUTE format('ALTER TABLE public.%I OWNER TO campusflow', t.tablename);
  END LOOP;
END $$;
\q
```
Die zweite Anweisung übergibt auch bereits angelegte Tabellen an `campusflow`. Die Daten bleiben erhalten.

**Schema und Tabellen:** Sie müssen nicht von Hand angelegt werden. Beim ersten Start legt die Anwendung
(Hibernate, `ddl-auto=update`) die Tabellen im Schema `public` der Datenbank `campusflow` an und fügt Demo-Räume
und Demo-Nutzer hinzu. Vorhandene Datensätze werden dabei nicht überschrieben.

---

## 4. Verbindungsdaten hinterlegen

Im Projekt selbst stehen **keine persönlichen Zugangsdaten**. In `src/main/resources/application.properties` stehen nur Platzhalter:

```
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/campusflow}
spring.datasource.username=${DB_USERNAME:campusflow}
spring.datasource.password=${DB_PASSWORD:}
```

Dein Passwort hinterlegst du auf **einem** dieser zwei Wege:

**Weg A (empfohlen): lokale Datei `application-local.properties`**

1. Editor öffnen und eintragen:
   ```
   DB_URL=jdbc:postgresql://localhost:5432/campusflow
   DB_USERNAME=campusflow
   DB_PASSWORD=DEIN_EIGENES_PASSWORT
   ```
2. **Datei → Speichern unter…** im Projektordner (neben `start.bat`), Dateiname `application-local.properties`,
   bei **Dateityp** „Alle Dateien (*.*)“ wählen. Sonst hängt Windows `.txt` an.

Diese Datei wird von Git ignoriert (`.gitignore`) und darf **nicht** ins Repository oder in eine ZIP-Datei.

**Weg B: Umgebungsvariablen nur für das aktuelle Fenster**

In einer Eingabeaufforderung im Projektordner:
```
set DB_USERNAME=campusflow
set DB_PASSWORD=DEIN_EIGENES_PASSWORT
start.bat
```
Die Werte gelten nur, solange dieses Fenster offen ist.

---

## 5. Starten

1. Im Projektordner doppelt auf **`start.bat`** klicken (oder Weg B aus Abschnitt 4).
2. Meldet Windows „Der Computer wurde durch Windows geschützt“: **„Weitere Informationen“**, dann **„Trotzdem ausführen“**.
3. Ein schwarzes Konsolenfenster öffnet sich. Das Skript prüft Java und den Port und startet die Anwendung.
   - **Erster Start:** Maven wird heruntergeladen, das dauert **2–5 Minuten**.
   - Fertig ist der Start, wenn in der Konsole **`Started CampusFlowAnwendung`** steht.
4. Der Browser öffnet **http://localhost:8080**. Falls nicht, die Adresse selbst eingeben.

> Das Konsolenfenster muss **offen bleiben**, solange CampusFlow laufen soll.

**Anmelden (Demo-Nutzer):**

| Rolle | Uni-Kennung | Passwort |
|---|---|---|
| Admin | `admin` | `admin` |
| Dozent | `dozent` | `pass` |
| Studentin | `student` | `pass` |

Auf dem Login-Bildschirm gibt es dafür auch Schnell-Login-Buttons.

---

## 6. Datenbankverbindung prüfen

**a) In der Konsole:** Nach dem Start steht `Started CampusFlowAnwendung`, und es gibt **keine** Meldung
wie `Connection refused` oder `password authentication failed`.

**b) Mit der Anwendung:** Anmelden und den Raumkatalog öffnen. Die Demo-Räume werden angezeigt.
Hinweis: Ist das Backend nicht erreichbar, wechselt die Oberfläche in einen Demo-Modus. Dann Abschnitt 10 prüfen.

**c) Direkt in der Datenbank:** „SQL Shell (psql)“ öffnen, bei **Database** und **Username** jeweils `campusflow` eingeben, dann:
```
\dt
SELECT count(*) FROM raeume;
```
`\dt` listet die Tabellen (u. a. `raeume`, `buchungen`, `nutzer`). Die Zahl zeigt, wie viele Räume gespeichert sind.

**d) Daten überstehen einen Neustart:** Einen Raum buchen, CampusFlow beenden (Abschnitt 8), neu starten.
Die Buchung ist noch vorhanden.

---

## 7. Wo die Daten gespeichert sind

- Die Daten liegen **nicht** im Projektordner, sondern im lokalen PostgreSQL-Server.
- Zuordnung: PostgreSQL auf `localhost:5432` → Datenbank **`campusflow`** → Schema **`public`**.
- Tabellen: `raeume`, `raum_ausstattung`, `raum_sperrzeitraeume`, `buchungen`, `nutzer`, `nutzer_rollen`.
- Den Ordner auf der Festplatte zeigt PostgreSQL selbst an (in psql als `postgres` angemeldet):
  ```
  SHOW data_directory;
  ```
  Standard ist z. B. `C:\Program Files\PostgreSQL\17\data`. In diesem Ordner **nichts** von Hand ändern oder löschen.
- Löschen oder Neu-Entpacken des Projektordners löscht die Daten **nicht**.

---

## 8. Beenden

- Im Konsolenfenster **Strg + C** drücken und „Batchvorgang abbrechen (J/N)?“ mit **J** beantworten, **oder**
- doppelt auf **`stop.bat`** klicken. Das beendet CampusFlow auch, wenn das Fenster nicht mehr auffindbar ist.

Die Daten bleiben in PostgreSQL erhalten.

---

## 9. Testdatenbank sicher zurücksetzen

Zum Testen verwendet ihr eine **eigene Testdatenbank** `campusflow_test`.
Nur diese darf zurückgesetzt werden. Die Datenbank `campusflow` wird **nie** gelöscht.

**Testdatenbank einmalig anlegen** (psql als `postgres`):
```
CREATE DATABASE campusflow_test OWNER campusflow;
```

**CampusFlow mit der Testdatenbank starten** (Eingabeaufforderung im Projektordner):
```
set DB_URL=jdbc:postgresql://localhost:5432/campusflow_test
set DB_USERNAME=campusflow
set DB_PASSWORD=DEIN_EIGENES_PASSWORT
start.bat
```
Prüfen: In psql als `campusflow` an der Datenbank `campusflow_test` anmelden und `\dt` eingeben. Die Tabellen sind dort angelegt.

**Testdatenbank zurücksetzen:**
1. CampusFlow beenden (Abschnitt 8).
2. psql als `postgres` öffnen und **genau** diese zwei Befehle eingeben. Vorher prüfen, dass dort `campusflow_test` steht:
   ```
   DROP DATABASE campusflow_test;
   CREATE DATABASE campusflow_test OWNER campusflow;
   ```
3. CampusFlow wieder mit der Testdatenbank starten. Tabellen und Demo-Daten werden neu angelegt.

> Achtung: `DROP DATABASE` löscht alle Daten der genannten Datenbank endgültig.
> Niemals `DROP DATABASE campusflow;` ausführen.

---

## 10. Probleme

| Meldung / Symptom | Ursache | Lösung |
|---|---|---|
| `[FEHLER] Java wurde nicht gefunden` | JDK fehlt oder nicht im PATH | JDK installieren (Abschnitt 1), „Add to PATH“ wählen, **neues** Fenster öffnen |
| `CampusFlow braucht Java 17 oder neuer` | altes Java wird gefunden | neues JDK installieren, `JAVA_HOME` auf das neue JDK setzen |
| `JAVA_HOME environment variable is not defined correctly` | `JAVA_HOME` zeigt auf `...\bin` oder einen alten Ordner | `JAVA_HOME` auf den JDK-Ordner **ohne** `\bin` setzen |
| `Connection refused` | PostgreSQL läuft nicht oder anderer Port | Windows-Suche „Dienste“ → `postgresql-x64-…` starten; Port in `DB_URL` prüfen |
| `password authentication failed for user "campusflow"` | Passwort passt nicht | `DB_PASSWORD` prüfen; in psql als `postgres` mit `\password campusflow` neu setzen |
| `database "campusflow" does not exist` | Datenbank fehlt | Abschnitt 3 ausführen |
| `permission denied for table …` / `must be owner of table …` | Datenbank oder Tabellen gehören `postgres` statt `campusflow` | Eigentümer ändern (Abschnitt 3, „Wenn die Datenbank schon existiert“) |
| `psql` wird im normalen cmd-Fenster nicht gefunden | psql steht unter Windows nicht im PATH | Im Startmenü **„SQL Shell (psql)“** öffnen |
| `application-local.properties` wird ignoriert | Datei heißt in Wahrheit `...properties.txt` oder liegt im falschen Ordner | Datei neben `start.bat` speichern, Dateityp „Alle Dateien“ (Abschnitt 4) |
| Login klappt nicht / „Demo-Modus“-Hinweis | Backend war beim Laden noch nicht fertig | warten bis `Started CampusFlowAnwendung`, dann **F5** |
| `[FEHLER] Port 8080 ist bereits belegt` | CampusFlow läuft schon oder anderes Programm | `stop.bat` ausführen **oder** `start.bat 8081` und http://localhost:8081 öffnen |
| Erster Start bricht beim Download ab | kein Internet, WLAN-Anmeldeseite, Proxy | anderes Netz (z. B. Handy-Hotspot), `start.bat` erneut |
| Fenster geht sofort wieder zu | Start direkt aus dem ZIP | ZIP vollständig entpacken (Abschnitt 2) |
| seltsame Pfadfehler | Sonderzeichen oder OneDrive im Pfad | Projekt nach `C:\dev\campusflow` verschieben |
| Umlaute in der Konsole sehen komisch aus (`Ã¼`) | Zeichensatz der Konsole | nur Darstellung, keine Auswirkung |

Bleibt ein Fehler hartnäckig: den Ordner `%USERPROFILE%\.m2\wrapper` löschen und neu starten.

---

*Erstellt für SP-43 (B-16). KI-Unterstützung: Entwurf mit Claude erstellt auf Basis von README-Windows.md und dem Code; geprüft und am laufenden System nachvollzogen durch Najiba Sulaimankhel.*
