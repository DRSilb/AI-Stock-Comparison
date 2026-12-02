package market;

import java.io.FileNotFoundException;
import java.util.Locale;
import java.util.Scanner;

/**
 * Starts the program, runs the menu, asks user for input.
 * prints out the data based on the United States system
 */
public class Main {

    public static void main(String[] args) {
        Locale.setDefault(Locale.US); // so numbers always print as 1,234.56

        String dataFolder = "data";
        if (args.length > 0) {
            dataFolder = args[0];
        }

        MarketDataManager dataManager = new MarketDataManager();
        try {
            dataManager.loadData(dataFolder);
        } catch (FileNotFoundException e) {
            System.out.println("ERROR: " + e.getMessage());
            System.out.println("Run the program from the project folder, or pass the data folder as an argument.");
            return;
        }

        System.out.println("Loaded " + dataManager.getTickers().size() + " stocks: "
                + String.join(", ", dataManager.getTickers()));

        AiAssistant aiAssistant = AiAssistant.fromEnvironment();
        if (!aiAssistant.isConfigured()) {
            System.out.println("Note: OPENAI_API_KEY is not set, so option 9 (AI Stock Comparison) will not work.");
        }

        MarketTerminal terminal = new MarketTerminal(dataManager, new Scanner(System.in), aiAssistant);
        terminal.run();
    }
}
