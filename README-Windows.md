# CampusFlow unter Windows starten

> **Maßgeblich ist die `STARTANLEITUNG.md`** (SP-43). Sie enthält zusätzlich: Datenbank-Eigentümer korrigieren,
> Datenbankverbindung prüfen, Speicherort der Daten und das sichere Zurücksetzen der Testdatenbank.
> Diese Datei bleibt als Kurzfassung erhalten.

Diese Anleitung ist für Windows 10 und Windows 11 und setzt keine Vorkenntnisse voraus.
CampusFlow ist eine Spring-Boot-Anwendung (Java). Backend und Weboberfläche starten zusammen.
PostgreSQL wird für die persistente Datenhaltung benötigt. Docker und Node.js sind nicht erforderlich.

---

## 1. Voraussetzungen

| Was | Version | Woher |
|---|---|---|
| Java JDK | **17 oder neuer** (empfohlen: 21) | https://adoptium.net/de/temurin/releases/ |
| PostgreSQL | **14 oder neuer**, lokal auf Port **5432** | https://www.postgresql.org/download/windows/ |
| Internetverbindung | nur beim **ersten** Start | lädt Maven und Bibliotheken (ca. 100 MB) |
| Browser | aktuell (Edge, Chrome, Firefox) | ist meist vorhanden |

Maven muss **nicht** installiert werden, das Projekt bringt den „Maven Wrapper“ (`mvnw.cmd`) mit.

### Java installieren (einmalig)

1. https://adoptium.net/de/temurin/releases/ öffnen.
2. Auswählen: Betriebssystem **Windows**, Architektur **x64**, Pakettyp **JDK**, Version **21**. Dann die **.msi**-Datei herunterladen.
3. Installer ausführen. Bei „Custom Setup“ diese Punkte auf **„Will be installed on local hard drive“** stellen:
   - **Add to PATH**
   - **Set JAVA_HOME variable**
4. Prüfen: Eine **neue** Eingabeaufforderung öffnen (Windows-Taste, dann `cmd` eingeben) und eintippen:
   ```
   java -version
   ```
   Die Ausgabe sollte etwa so beginnen: `openjdk version "21.0.x"`.

---

## 2. Projekt vorbereiten

1. Die Datei `campusflow-windows.zip` **vollständig entpacken**: Rechtsklick, dann „Alle extrahieren…“.
   Nicht direkt aus dem ZIP heraus starten.
2. Am besten in einen kurzen Pfad **ohne Leerzeichen und Umlaute** entpacken, z. B. `C:\dev\campusflow`.
   (Desktop oder OneDrive funktionieren meist auch, sind aber eine häufige Fehlerquelle.)

---

### PostgreSQL einrichten

1. PostgreSQL installieren, Port **5432** beibehalten und ein Passwort für den Administrator
   `postgres` festlegen.
2. Die **SQL Shell (psql)** öffnen. Server, Datenbank und Port mit Enter bestätigen; als
   Benutzer `postgres` anmelden und das Installationspasswort eingeben.
3. Rolle und Datenbank anlegen. `\password` fragt nach einem eigenen Passwort:
   ```
   CREATE ROLE campusflow LOGIN;
   \password campusflow
   CREATE DATABASE campusflow OWNER campusflow;
   \q
   ```
   Falls Rolle oder Datenbank schon existieren, nicht erneut anlegen; das Passwort der Rolle
   lässt sich mit `\password campusflow` setzen oder ändern.
4. Verbindung wie die Anwendung testen: Im Windows-Startmenü **„SQL Shell (psql)“**
   öffnen. Server und Port mit Enter bestätigen. Bei **Database** und **Username** jeweils
   `campusflow` eingeben und anschließend das eben gesetzte Passwort eingeben.

5. Im Projektordner eine lokale, nicht versionierte `application-local.properties` anlegen:
   Die Datei im Editor über **Datei → Speichern unter…** speichern. Bei **Dateityp**
   **„Alle Dateien (*.*)“** auswählen, sonst hängt Windows möglicherweise `.txt` an den
   Dateinamen an.
   ```
   DB_URL=jdbc:postgresql://localhost:5432/campusflow
   DB_USERNAME=campusflow
   DB_PASSWORD=DEIN_EIGENES_PASSWORT
   ```
   Das Passwort muss mit dem zuvor für PostgreSQL gesetzten Passwort übereinstimmen. Diese
   Datei bleibt lokal und darf nicht ins Repository oder in die ZIP-Datei aufgenommen werden.

Beim ersten Start erzeugt Hibernate die benötigten Tabellen im Schema `public` automatisch.
Die Anwendung legt außerdem Demo-Räume an, sofern deren IDs noch nicht vorhanden sind.

## 3. Starten

1. Im entpackten Ordner doppelt auf **`start.bat`** klicken.
2. Falls Windows „Der Computer wurde durch Windows geschützt“ meldet: **„Weitere Informationen“** und dann **„Trotzdem ausführen“** wählen.
3. Ein schwarzes Konsolenfenster öffnet sich. Das Skript prüft Java und den Port und startet dann die Anwendung.
   - **Erster Start:** Maven wird heruntergeladen, das dauert je nach Internet **2–5 Minuten**.
   - Fertig ist die Anwendung, wenn in der Konsole `Started CampusFlowAnwendung` steht.
4. Der Browser öffnet sich automatisch mit **http://localhost:8080**. Falls nicht, diese Adresse selbst eingeben.

> Das Konsolenfenster muss **offen bleiben**, solange CampusFlow laufen soll.

---

## 4. Ausprobieren (Smoke-Test)

Nach `Started CampusFlowAnwendung` in PowerShell die Raumliste abrufen:

```
Invoke-RestMethod http://localhost:8080/api/v1/raeume
```

Eine erfolgreiche Antwort (beim ersten Start mit Demo-Räumen) bestätigt, dass die Anwendung
eine Datenbankabfrage ausgeführt hat. Dieselbe Abfrage nach einem Anwendungsneustart wiederholen,
um gespeicherte Daten zu prüfen.

Auf dem Login-Screen gibt es Schnell-Login-Buttons:

| Rolle | Uni-Kennung | Passwort | Rechte |
|---|---|---|---|
| Admin | `admin` | `admin` | Räume anlegen, bearbeiten, sperren und entsperren, Rollen verwalten |
| Dozent | `dozent` | `pass` | Räume ansehen und buchen, eigene Buchungen ändern und stornieren |
| Studentin | `student` | `pass` | Räume ansehen und buchen, eigene Buchungen ändern und stornieren |

Kurzer Test nach dem Demo-Drehbuch der Gruppe:

1. **Login als Admin**: Es erscheint der Toast „Login erfolgreich!“.
2. **Falsches Passwort** (`admin` / `falsch123`): Es erscheint der Toast „Login fehlgeschlagen (401)“.
3. **Raumkatalog → Raum anlegen** mit Kapazität 20: Der Raum erscheint in der Liste.
4. **Raum mit Kapazität -5** anlegen: Es kommt die Fehlermeldung `UNGUELTIGE_DATEN` (HTTP 422).
5. Als **Studentin** einen Raum buchen, dann als **Admin** den Raum sperren: Die Buchung wird automatisch storniert.

Die REST-API ist unter `http://localhost:8080/api/v1` erreichbar (siehe `campusflow_openapi.md`).
In der Windows-Eingabeaufforderung funktioniert `curl` mit einer Besonderheit: JSON in **doppelten** Anführungszeichen und innere Anführungszeichen mit `\"` maskieren:

```
curl -X POST http://localhost:8080/api/v1/auth/login -H "Content-Type: application/json" -d "{\"uniKennung\":\"admin\",\"credential\":\"admin\"}"
```

Bequemer geht es mit **Postman** oder **Bruno**.

> **Hinweis:** Im Live-Modus werden Räume, Buchungen und Sperrzeiten in PostgreSQL gespeichert
> und bleiben nach einem Neustart erhalten. Der Login-Schnelltest verwendet Demo-Nutzer.

---

## 5. Beenden

- Das Konsolenfenster schließen **oder** darin **Strg + C** drücken (Frage „Batchvorgang abbrechen (J/N)?“ mit `J` beantworten).
- Alternativ: Doppelklick auf **`stop.bat`**. Das beendet CampusFlow, auch wenn das Fenster nicht mehr auffindbar ist.

## 6. Tests ausführen

Doppelklick auf **`test.bat`**. Das führt die automatisierten JUnit-Tests aus (`mvnw.cmd test`).

## 7. In der IDE öffnen (optional)

In **IntelliJ IDEA** oder **VS Code** (mit dem „Extension Pack for Java“) den Ordner öffnen. Die IDE erkennt das Maven-Projekt (`pom.xml`).
Gestartet wird über die Klasse `de.campusflow.CampusFlowAnwendung`, dort `main` ausführen.

---

## 8. Probleme und Lösungen

| Meldung / Symptom | Ursache | Lösung |
|---|---|---|
| `[FEHLER] Java wurde nicht gefunden` | JDK fehlt oder steht nicht im PATH | JDK installieren (Abschnitt 1), dabei „Add to PATH“ wählen, **neues** Fenster öffnen |
| `CampusFlow braucht Java 17 oder neuer` | Altes Java (z. B. 8 oder 11) wird gefunden | Neues JDK installieren; `JAVA_HOME` auf das neue JDK setzen (Windows-Suche: „Umgebungsvariablen“) |
| `JAVA_HOME environment variable is not defined correctly` | `JAVA_HOME` zeigt auf `...\bin` oder einen alten Ordner | `JAVA_HOME` auf den JDK-Ordner **ohne** `\bin` setzen, z. B. `C:\Program Files\Eclipse Adoptium\jdk-21...` |
| `Connection refused` / PostgreSQL nicht erreichbar | PostgreSQL läuft nicht oder hört auf einem anderen Port | PostgreSQL-Dienst starten und `DB_URL` bzw. `application-local.properties` prüfen |
| `password authentication failed` | Benutzername oder Passwort stimmt nicht | `DB_USERNAME` und `DB_PASSWORD` in `application-local.properties` prüfen; das PostgreSQL-Passwort bei Bedarf in psql mit `\password campusflow` neu setzen |
| `database "campusflow" does not exist` | Datenbank wurde noch nicht angelegt | PostgreSQL einrichten (Abschnitt „PostgreSQL einrichten“) |
| `[FEHLER] Port 8080 ist bereits belegt` | CampusFlow läuft schon oder ein anderes Programm nutzt 8080 | `stop.bat` ausführen **oder** auf anderem Port starten: In der Eingabeaufforderung im Projektordner `start.bat 8081` eingeben, dann http://localhost:8081 öffnen |
| Erster Start bricht beim Download ab (`Invoke-WebRequest`, `Could not transfer artifact`, Zeitüberschreitung) | Keine Internetverbindung, WLAN-Anmeldeseite, Firmen-/Uni-Proxy | Anderes Netz versuchen (z. B. eduroam oder Handy-Hotspot), dann `start.bat` erneut ausführen |
| Fenster geht sofort wieder zu | Start direkt aus dem ZIP | ZIP vollständig entpacken (Abschnitt 2) |
| `Das System kann den angegebenen Pfad nicht finden` oder seltsame Pfadfehler | Sonderzeichen im Pfad (`&`, `!`, `%`, Umlaute) oder OneDrive-Ordner | Projekt nach `C:\dev\campusflow` verschieben |
| Virenscanner blockiert `mvnw.cmd` / Download | Schutzsoftware | Ausnahme für den Projektordner und `%USERPROFILE%\.m2` zulassen |
| Umlaute in der Konsole sehen komisch aus (`Ã¼`) | Konsolen-Zeichensatz | Nur Darstellung, Funktion nicht betroffen |
| Browser zeigt „Diese Seite ist nicht erreichbar“ | Anwendung noch nicht fertig gestartet | Warten, bis `Started CampusFlowAnwendung` in der Konsole steht, dann neu laden |
| Seite zeigt Hinweis auf „Demo-/Mock-Modus“ | Backend war beim Laden nicht erreichbar | Seite neu laden (F5), sobald das Backend läuft |

Wenn ein Fehler hartnäckig bleibt, kann man den lokalen Maven-Zwischenspeicher löschen und neu starten:
den Ordner `%USERPROFILE%\.m2\wrapper` löschen (im Explorer in die Adresszeile eingeben).

---

## Für macOS / Linux

```
./mvnw spring-boot:run
```
