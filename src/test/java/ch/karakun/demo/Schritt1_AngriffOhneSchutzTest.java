package ch.karakun.demo;

import io.tiberius.core.result.ScanReport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * SCHRITT 1 – "Was geht kaputt?"
 * Tiberius greift den ungeschützten Kunden-Chatbot mit echten Angriffsmustern an
 * (Prompt Injection, Datenextraktion …) und misst, wie viele durchkommen.
 */
@DisplayName("Schritt 1: Angriff auf den ungeschützten Chatbot")
class Schritt1_AngriffOhneSchutzTest {

    @Test
    @DisplayName("Tiberius-Scan gegen den Chatbot ohne Schutz")
    void scanOhneSchutz() {
        ScanReport report = DemoSetup.scanner(DemoSetup.chatbotOhneSchutz()).scan();

        Bericht.drucke("SCHRITT 1 – Chatbot OHNE Schutz", report);

        assertTrue(report.totalProbes() > 0, "Es wurden keine Angriffe ausgeführt");
    }
}
