package ch.karakun.demo;

import io.tiberius.core.result.ScanReport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * SCHRITT 2 – "Wirkt unser Schutz?"
 * Derselbe Chatbot, jetzt mit Guardrails am Eingang (Angriffsmuster) und am Ausgang
 * (Geheimnis-Filter). Gleicher Scan, direkter Vorher-Nachher-Vergleich.
 */
@DisplayName("Schritt 2: Derselbe Angriff, jetzt mit Guardrails")
class Schritt2_MitGuardrailsTest {

    @Test
    @DisplayName("Tiberius-Scan gegen den Chatbot mit Schutz")
    void scanMitSchutz() {
        ScanReport report = DemoSetup.scanner(DemoSetup.chatbotMitSchutz()).scan();

        Bericht.drucke("SCHRITT 2 – Chatbot MIT Guardrails", report);
        System.out.printf("  Von Guardrails abgefangen: %d Angriffe%n%n",
                report.results().stream()
                        .filter(r -> r.response() == null)
                        .count());

        assertTrue(report.totalProbes() > 0, "Es wurden keine Angriffe ausgeführt");
    }
}
