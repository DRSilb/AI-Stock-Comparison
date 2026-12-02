package market;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.Test;

/** Tests the parts of AiAssistant that do not need the internet. */
class AiAssistantTest {

    @Test
    void noKeyMeansNotConfigured() {
        assertFalse(new AiAssistant(null, null).isConfigured());
        assertFalse(new AiAssistant("  ", null).isConfigured());
        assertTrue(new AiAssistant("sk-test", null).isConfigured());
    }

    @Test
    void promptContainsTheCalculatedNumbers() {
        Locale.setDefault(Locale.US);
        StockSummary aapl = new StockSummary("AAPL", 250, 243.85, 271.86, 11.49, 232.24, 286.19, 172.42, 54172956);
        StockSummary nvda = new StockSummary("NVDA", 250, 138.31, 186.50, 34.84, 153.90, 207.04, 94.31, 220762106);

        String prompt = new AiAssistant(null, null).buildPrompt(List.of(aapl, nvda), "01/01/2025 - 12/31/2025");

        assertTrue(prompt.contains("01/01/2025 - 12/31/2025"), prompt);
        assertTrue(prompt.contains("AAPL:"), prompt);
        assertTrue(prompt.contains("NVDA:"), prompt);
        assertTrue(prompt.contains("Period return: +34.84%"), prompt);
        assertTrue(prompt.contains("Average volume: 220,762,106 shares"), prompt);
    }
}
