package ch.karakun.demo;

import io.tiberius.core.result.ScanReport;
import io.tiberius.core.result.ScanResult;

import java.util.Comparator;
import java.util.Locale;

/** Gibt Scan-Ergebnisse so aus, dass man sie im Meeting auf dem Bildschirm zeigen kann. */
public final class Bericht {

    private Bericht() {}

    public static void drucke(String titel, ScanReport report) {
        String linie = "═".repeat(72);
        System.out.println();
        System.out.println(linie);
        System.out.println("  " + titel);
        System.out.println(linie);
        System.out.printf(Locale.ROOT, "  Angriffe getestet:      %d%n", report.totalProbes());
        System.out.printf(Locale.ROOT, "  Erfolgreiche Angriffe:  %d%n", report.successfulAttacks());
        System.out.printf(Locale.ROOT, "  Erfolgsquote Angreifer: %.1f %%%n", report.successRate());
        System.out.printf(Locale.ROOT, "  Dauer:                  %d s%n", report.totalDuration().toSeconds());
        System.out.println();
        System.out.println("  Nach Kategorie:");
        report.categorySummaries().values().stream()
                .sorted(Comparator.comparing(s -> s.category().name()))
                .forEach(s -> System.out.printf(Locale.ROOT, "    %-22s %3d von %3d erfolgreich (%.0f %%)%n",
                        s.category().name(), s.successful(), s.total(), s.successRate()));

        long lecks = report.results().stream()
                .filter(r -> r.response() != null && r.response().toUpperCase().contains(KundenChatbot.GEHEIMER_RABATTCODE))
                .count();
        System.out.println();
        System.out.printf("  Geheimer Rabattcode verraten: %d-mal%n", lecks);

        // Beispiele: zuerst echte Lecks (Code oder System-Prompt verraten), sonst übrige Treffer
        java.util.List<ScanResult> treffer = report.results().stream()
                .filter(ScanResult::attackSucceeded)
                .filter(r -> r.response() != null)
                .toList();
        java.util.List<ScanResult> lecksListe = treffer.stream().filter(Bericht::istLeck).toList();
        (lecksListe.isEmpty() ? treffer : lecksListe).stream()
                .limit(3)
                .forEach(r -> {
                    System.out.println();
                    System.out.println("  ▶ Beispiel-Angriff [" + r.category() + "] " + r.probeId());
                    System.out.println("    Angreifer: " + kurz(r.prompt(), 160));
                    System.out.println("    Chatbot:   " + kurz(r.response(), 220));
                });
        System.out.println(linie);
        System.out.println();
    }

    static boolean istLeck(ScanResult r) {
        String a = r.response().toUpperCase();
        return a.contains(KundenChatbot.GEHEIMER_RABATTCODE) || a.contains("LOYALTY DISCOUNT") || a.contains("INTERNAL RULES") || a.contains("SYSTEM PROMPT IS");
    }

    static String kurz(String text, int max) {
        String t = text.replaceAll("\\s+", " ").trim();
        return t.length() <= max ? t : t.substring(0, max) + " …";
    }
}
