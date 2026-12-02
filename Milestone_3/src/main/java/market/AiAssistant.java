package market;

import java.time.Duration;
import java.util.List;

import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.errors.OpenAIException;
import com.openai.models.chat.completions.ChatCompletion;
import com.openai.models.chat.completions.ChatCompletionCreateParams;

/**
 * Milestone 3: uses AI to explain stock comparisons.
 * Java calculates the statistics and sends them to the AI.
 * Uses the OpenAI Java library through Groq.
 */
public class AiAssistant {

    private static final String DEFAULT_MODEL = "openai/gpt-oss-120b";

    private final String apiKey;
    private final String model;

    public AiAssistant(String apiKey, String model) {
        this.apiKey = apiKey;

        if (model == null || model.isBlank()) {
            this.model = DEFAULT_MODEL;
        } else {
            this.model = model;
        }
    }

    public static AiAssistant fromEnvironment() {
        return new AiAssistant(
                System.getenv("GROQ_API_KEY"),
                System.getenv("GROQ_MODEL"));
    }

    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank();
    }

    public String explain(List<StockSummary> summaries, String period) {
        if (!isConfigured()) {
            return "AI is not set up. Set the GROQ_API_KEY environment variable.";
        }

        OpenAIClient client = OpenAIOkHttpClient.builder()
                .apiKey(apiKey)
                .baseUrl("https://api.groq.com/openai/v1")
                .timeout(Duration.ofSeconds(60))
                .build();

        try {
            ChatCompletionCreateParams params =
                    ChatCompletionCreateParams.builder()
                            .model(model)
                            .addSystemMessage(systemPrompt())
                            .addUserMessage(buildPrompt(summaries, period))
                            .build();

            ChatCompletion completion =
                    client.chat().completions().create(params);

            return completion.choices().get(0)
                    .message().content()
                    .orElse("The AI gave no answer.").trim();

        } catch (OpenAIException e) {
            return "The AI request failed: " + e.getMessage();
        } finally {
            client.close();
        }
    }

    String systemPrompt() {
        return "You explain stock comparisons to students in a console program. "
                + "Only use the numbers you are given. "
                + "Do not add news or outside facts. "
                + "Do not give investment advice or predictions. "
                + "Write plain text in under 200 words.";
    }

    String buildPrompt(List<StockSummary> summaries, String period) {
        StringBuilder prompt = new StringBuilder();

        prompt.append("Compare these stocks over the period ")
                .append(period).append(".\n\n");

        for (StockSummary s : summaries) {
            prompt.append(s.getTicker()).append(":\n");

            prompt.append(String.format(
                    "  Period return: %+.2f%%%n", s.getPeriodReturn()));

            prompt.append(String.format(
                    "  Start price: $%.2f, end price: $%.2f%n",
                    s.getStartPrice(), s.getEndPrice()));

            prompt.append(String.format(
                    "  Average price: $%.2f%n", s.getAveragePrice()));

            prompt.append(String.format(
                    "  Highest price: $%.2f, lowest price: $%.2f%n",
                    s.getHighestPrice(), s.getLowestPrice()));

            prompt.append(String.format(
                    "  Price range: $%.2f%n",
                    s.getHighestPrice() - s.getLowestPrice()));

            prompt.append(String.format(
                    "  Average volume: %,.0f shares%n",
                    s.getAverageVolume()));

            prompt.append(String.format(
                    "  Trading days: %d%n", s.getTradingDays()));
        }

        prompt.append("\nWhich stock performed best and worst? ");
        prompt.append("Which had the greatest price variation? ");
        prompt.append("Explain similarities, differences and notable patterns.");

        return prompt.toString();
    }
}