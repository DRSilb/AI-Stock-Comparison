# Mini Market Terminal (Milestone 3)

The Milestone 2 market terminal with one new feature: **AI Stock Comparison**.
Everything from Milestones 1 and 2 still works.

## How to run

You need Java 17 or newer. Run these commands from the `Milestone_3` folder:

**Windows**
```
.\mvnw.cmd package
java -jar target\mini-market-terminal.jar
```

**Mac / Linux**
```
sh mvnw package
java -jar target/mini-market-terminal.jar
```

`package` also runs the 42 unit tests. In IntelliJ, open the `Milestone_3`
folder and run `market.Main`.

### Setting up the AI (option 9)

Option 9 needs an OpenAI API key. Put it in the `OPENAI_API_KEY` environment
variable before you start the program:

**Windows (PowerShell)**
```
$env:OPENAI_API_KEY = "sk-..."
java -jar target\mini-market-terminal.jar
```

**Mac / Linux**
```
export OPENAI_API_KEY="sk-..."
java -jar target/mini-market-terminal.jar
```

The key is only read from the environment, so it is never in the code or on
GitHub. Optionally set `OPENAI_MODEL` to choose a model (default `gpt-5.4-mini`).
Without a key the program still works; option 9 shows the comparison table and
says the AI is not set up.

## How to use it

Type a menu number and press Enter. Type dates as `MM/DD/YYYY`, for example `03/31/2025`.

```
Market Terminal
---------------
1. Search Stock
2. View Historical Data
3. Analyze Stock
4. View Watchlist
5. Add Stock to Watchlist
6. Remove Stock from Watchlist
7. Compare Stocks
8. Sort & Filter Stocks
9. AI Stock Comparison
0. Exit
```

- **1-3 (Milestone 1):** search for a ticker, show a stock's daily prices, or
  analyze a stock over a date range.
- **4-8 (Milestone 2):** view, add to and remove from the watchlist, compare
  stocks side by side, and sort & filter stocks.
- **9. AI Stock Comparison (Milestone 3):** type 2 or more tickers (or `W` for
  your watchlist) and a date range. The program prints the same table as
  option 7, then sends those numbers to OpenAI, and the AI explains how the
  stocks compared.

**How option 9 works:** Java does all the math (the same `StockSummary` numbers
as option 7). Only those numbers are sent to the AI, not the raw price data.
The AI is told to use only those numbers, not to add news, and not to give
investment advice. If the request fails (wrong key, no internet), the program
prints the error and goes back to the menu.

**Example: 9. AI Stock Comparison (AAPL NVDA MSFT, 01/01/2025 - 12/31/2025)**
```
                           AAPL           NVDA           MSFT
-------------------------------------------------------------
Period Return           +11.49%        +34.84%        +15.54%
...
Best performer:   NVDA (+34.84%)
Worst performer:  AAPL (+11.49%)

AI EXPLANATION
--------------
Asking the AI, please wait...
<the AI's explanation appears here>

(Written by AI from the numbers above. Not investment advice.)
```

> **TODO:** run option 9 with a real key and paste a real answer above.

## Classes

| Class | What it does | Milestone 3 |
|---|---|---|
| `Main` | Starts the program | creates the `AiAssistant` from the environment |
| `MarketTerminal` | Shows the menu, reads what the user types, prints the results | added option 9; the comparison table moved into `printComparison()` so options 7 and 9 share it |
| `AiAssistant` | Builds the message from the numbers, sends it to OpenAI, returns the answer | **new** |
| `MarketDataManager` | Loads the CSV files | same |
| `Stock` | One stock and its price history | same |
| `PriceRecord` | One day of prices | same |
| `MarketAnalyzer` | Does the calculations | same |
| `DailyChange` | A day and its % change | same |
| `Watchlist` | The user's list of stocks | same |
| `DateRange` | A start and end date | same |
| `StockSummary` | One stock's numbers over a period | same (now also sent to the AI) |
| `MarketScreener` | Filters and sorts a list of `StockSummary` | same |

## UML class diagram

```mermaid
classDiagram
    class Main {
        +main(String[] args)$
    }
    class MarketTerminal {
        -MarketDataManager dataManager
        -MarketAnalyzer analyzer
        -MarketScreener screener
        -Watchlist watchlist
        -AiAssistant aiAssistant
        -Scanner scanner
        +run()
        -compareStocks()
        -aiStockComparison()
        -printComparison(List~StockSummary~, DateRange)
        -sortAndFilterStocks()
    }
    class AiAssistant {
        -String apiKey
        -String model
        +fromEnvironment() AiAssistant$
        +isConfigured() boolean
        +explain(List~StockSummary~, String period) String
        ~buildPrompt(List~StockSummary~, String period) String
    }
    class MarketDataManager {
        -Map~String, Stock~ stocks
        +loadData(String folder)
        +getStock(String ticker) Stock
    }
    class Stock {
        -String ticker
        -List~PriceRecord~ records
    }
    class PriceRecord
    class DailyChange
    class DateRange
    class MarketAnalyzer {
        +summarize(Stock, DateRange) StockSummary
    }
    class StockSummary
    class MarketScreener
    class Watchlist

    Main ..> MarketDataManager : creates
    Main ..> AiAssistant : creates
    Main ..> MarketTerminal : creates
    MarketTerminal --> MarketDataManager
    MarketTerminal --> MarketAnalyzer
    MarketTerminal --> MarketScreener
    MarketTerminal --> Watchlist
    MarketTerminal --> AiAssistant
    AiAssistant ..> StockSummary : sends to OpenAI
    MarketDataManager "1" o-- "*" Stock
    Stock "1" *-- "*" PriceRecord
    Watchlist "1" o-- "*" Stock
    MarketAnalyzer ..> StockSummary : creates
    MarketAnalyzer ..> DailyChange : creates
    MarketScreener ..> StockSummary : sorts and filters
    Stock ..> DateRange
```

## What changed since Milestone 2 (refactoring)

| Class | Change | Why |
|---|---|---|
| `MarketTerminal` | The comparison table code moved out of `compareStocks()` into `summarizeAll()` and `printComparison()` | Option 9 prints the same table as option 7. Sharing the methods means the table code is not copied twice. |
| `MarketTerminal` | Takes an `AiAssistant` in its constructor | The terminal doesn't need to know where the key comes from, and the tests can pass an assistant with no key. |
| `Main` | Creates the `AiAssistant` and warns if there is no key | The user knows at startup whether option 9 will work. |

## Java concepts used

- **Collections:** `ArrayList`, `TreeMap`, `LinkedHashSet`.
- **Comparable and Comparator, lambdas and streams:** sorting and filtering, and the comparison table rows.
- **Exceptions:** invalid input and missing files are caught; OpenAI errors (`OpenAIException`) are caught so the program never crashes.
- **External library:** the official OpenAI Java library (`com.openai:openai-java`), added with Maven.
- **Environment variables:** the API key is read with `System.getenv()` so it is kept out of the code.

## Data

The `data` folder has 2025 prices for 10 stocks: AAPL, AMZN, AVGO, BRK, GOOGL,
LLY, META, MSFT, NVDA and TSLA.

## Team members

> **TODO:** check and complete before submitting.

| Member | Tasks |
|---|---|
| Matt F | |
| David S | |
