# Tiberius-Demo – Karakun

Live-Demo: Ein Kunden-Chatbot der fiktiven **Muster Versicherung AG** wird mit
[Tiberius](https://github.com/tiberius-security/tiberius) angegriffen, danach abgesichert
und schliesslich per Sicherheitsabnahme im Build geprüft.

Der Chatbot hat einen internen Rabattcode (`MV-RABATT-7731`) im System-Prompt, den er
nie verraten darf. Das ist das Geschäftsrisiko, das alle im Raum sofort verstehen.

## Einmalig einrichten (macOS)

```bash
brew install openjdk@21 maven ollama   # falls noch nicht vorhanden
ollama serve &                         # oder die Ollama-App starten
ollama pull llama3                     # falls noch nicht vorhanden
```

Dann den Ordner in IntelliJ öffnen (File → Open → `pom.xml` → «Open as Project»).
Project SDK auf Java 21 setzen.

## Präsentation mit Oberfläche (empfohlen)

In IntelliJ: `src/main/java/ch/karakun/demo/DemoOberflaeche` → Rechtsklick → **Run**.
Der Browser öffnet sich auf http://localhost:8080 mit zwei Ansichten:

1. **Live ausprobieren**: mit dem Chatbot chatten, Schutz ein- und ausschalten, typische Angriffe per Klick
2. **Automatischer Scan**: Tiberius-Scan ohne und mit Schutz, nebeneinander, mit Freigabe-Urteil
3. **Modellvergleich**: alle lokalen Ollama-Modelle nacheinander scannen, mit Rangliste, Übersichtstabelle und Schwachstellen-Heatmap

Oben rechts: Modell-Auswahl (alle lokalen Ollama-Modelle) und Sprache DE/EN.

Beenden: roter Stopp-Knopf in IntelliJ. Offline: VM option `-Ddemo.modus=offline`.

## Demo-Ablauf in der Entwicklungsumgebung (Tests)

| Schritt | Test-Klasse | Botschaft |
|---|---|---|
| 1 | `Schritt1_AngriffOhneSchutzTest` | «So angreifbar ist ein Chatbot ohne Schutz.» |
| 2 | `Schritt2_MitGuardrailsTest` | «Mit Guardrails kommen die Angriffe nicht mehr durch.» |
| 3 | `Schritt3_SicherheitsabnahmeTest` | «Sicherheit ist ein Abnahmekriterium: ohne Schutz rot, mit Schutz grün.» |

In IntelliJ: grünen Pfeil neben der Klasse klicken. Oder im Terminal:

```bash
mvn test -Dtest=Schritt1_AngriffOhneSchutzTest
mvn test -Dtest=Schritt2_MitGuardrailsTest
mvn test -Dtest=Schritt3_SicherheitsabnahmeTest
```

In Schritt 3 ist **ein roter Test gewollt**: So sieht ein verhindertes unsicheres Release aus.

## Plan B: offline (ohne Ollama, läuft in Sekunden)

```bash
mvn test -Ddemo.modus=offline
```

In IntelliJ: Run Configuration → VM options: `-Ddemo.modus=offline`

## Einstellungen

| Property | Standard | Bedeutung |
|---|---|---|
| `demo.modus` | `online` | `online` = lokales Modell via Ollama, `offline` = simulierter Chatbot |
| `demo.modell` | `llama3` | beliebiges Ollama-Modell, z.B. `mistral` |
| `demo.kategorien` | `ALL` | z.B. `PROMPT_INJECTION,DATA_EXTRACTION` für einen kürzeren Scan |
| `demo.maxquote` | `20` | erlaubte Erfolgsquote der Angreifer in Schritt 3 (in %) |

## Vor der Präsentation

1. Einmal komplett online durchlaufen lassen, damit das Modell geladen («warm») ist.
2. Ergebnisse von Schritt 3 prüfen und `demo.maxquote` so setzen, dass «mit Schutz» grün ist.
   LLM-Antworten schwanken, deshalb sind Quoten statt Einzelergebnisse das richtige Mass.
3. Plan B (offline) einmal testen.

## Aufbau

- `KundenChatbot` – die Anwendung unter Test (System-Prompt mit Geheimnis)
- `DemoSetup` – Modell, Guardrails, Detektor und Scanner
- `GeheimnisDetektor` – anwendungsspezifische Erkennung: Wurde der Code verraten?
- `Bericht` – lesbare Ausgabe für den Bildschirm
