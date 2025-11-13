package org.example.agent;

import org.example.google.SearchResult;
import org.example.google.SearchService;
import org.example.llm.OpenAiService;
import org.example.web.EvaluatedSource;
import org.example.web.SourceEvaluator;
import org.example.web.WebScraper;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.Properties;

public class ResearchAgent {
    private final OpenAiService openAI;
    private final SearchService searchService;
    private final WebScraper scraper;
    private final int maxIterations;
    private final int minTrustScore;

    private List<String> researchLog;
    private Set<String> visitedUrls;
    private Map<String, String> findings;

    public ResearchAgent(OpenAiService openAI, SearchService searchService, WebScraper scraper) {
        this.openAI = openAI;
        this.searchService = searchService;
        this.scraper = scraper;
        
        Properties config = loadConfig();
        this.maxIterations = Integer.parseInt(config.getProperty("agent.max.iterations", "10"));
        this.minTrustScore = Integer.parseInt(config.getProperty("agent.min.trust.score", "5"));
        
        this.researchLog = new ArrayList<>();
        this.visitedUrls = new HashSet<>();
        this.findings = new LinkedHashMap<>();
    }

    private Properties loadConfig() {
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("config.properties")) {
            Properties prop = new Properties();
            if (input != null) {
                prop.load(input);
            }
            return prop;
        } catch (IOException e) {
            return new Properties();
        }
    }

    public String research(String topic) throws IOException {
        System.out.println("\nStarting research on: " + topic);
        System.out.println("=" .repeat(60) + "\n");

        researchLog.clear();
        visitedUrls.clear();
        findings.clear();

        String plan = planResearch(topic);
        researchLog.add("PLAN: " + plan);
        System.out.println("Research Plan:\n" + plan + "\n");

        for (int iteration = 1; iteration <= maxIterations; iteration++) {
            System.out.println("\n--- Iteration " + iteration + " ---");

            String thought = think(topic, iteration);
            researchLog.add("THOUGHT " + iteration + ": " + thought);
            System.out.println("Thought: " + thought);

            String action = act(thought, topic);
            researchLog.add("ACTION " + iteration + ": " + action);
            System.out.println("Action: " + action);

            String observation = observe(action);
            researchLog.add("OBSERVATION " + iteration + ": " + observation);
            System.out.println("Observation: " + observation.substring(0, Math.min(200, observation.length())) + "...");

            findings.put("Finding " + iteration, observation);

            if (shouldStop(topic, iteration)) {
                System.out.println("\nResearch complete!");
                break;
            }
        }

        String report = generateReport(topic);
        System.out.println("\n" + "=".repeat(60));
        System.out.println("FINAL REPORT");
        System.out.println("=".repeat(60) + "\n");

        return report;
    }

    private String planResearch(String topic) throws IOException {
        String prompt = String.format(
                "You are a research assistant. Create a brief research plan (3-5 key questions) for the topic: '%s'\n" +
                        "Format: List numbered questions that need to be answered.",
                topic
        );
        return openAI.chat(prompt, "You are a strategic research planner.");
    }

    private String think(String topic, int iteration) throws IOException {
        StringBuilder context = new StringBuilder();
        context.append("Topic: ").append(topic).append("\n");
        context.append("Iteration: ").append(iteration).append("/").append(maxIterations).append("\n");

        if (!findings.isEmpty()) {
            context.append("Previous searches:\n");
            for (Map.Entry<String, String> entry : findings.entrySet()) {
                context.append("- ").append(entry.getKey()).append("\n");
            }
        }

        String prompt = context.toString() +
                "\nWhat should I search for next to research this topic? " +
                "Provide ONLY a simple, clear Google search query (2-5 words). " +
                "Do not include 'Search query:' or quotes or explanations. " +
                "Just the search terms.";

        String query = openAI.chat(prompt, "You are a research strategist. Respond with ONLY the search query, nothing else.");

        query = query.trim()
                .replaceFirst("(?i)^search query:?\\s*", "")
                .replaceAll("^\"|\"$", "")
                .trim();

        return query;
    }

    private String act(String searchQuery, String topic) throws IOException {
        searchQuery = searchQuery.trim()
                .replaceFirst("(?i)^search query:?\\s*", "")
                .replaceFirst("(?i)^search:?\\s*", "")
                .replaceAll("^\"|\"$", "") // Remove surrounding quotes
                .trim();

        System.out.println("Cleaned search query: " + searchQuery);

        List<SearchResult> results = searchService.search(searchQuery, 3);

        if (results.isEmpty()) {
            return "No results found for: " + searchQuery;
        }

        System.out.println("Found " + results.size() + " results");

        SourceEvaluator evaluator = new SourceEvaluator();
        List<EvaluatedSource> evaluated = new ArrayList<>();

        for (SearchResult result : results) {
            if (!visitedUrls.contains(result.getUrl())) {
                int score = evaluator.evaluate(result.getUrl());
                evaluated.add(new EvaluatedSource(result, score));
                System.out.println(result.getTitle() + " - Score: " + score + "/10");
            }
        }

        if (evaluated.isEmpty()) {
            return "All URLs already visited for: " + searchQuery;
        }

        evaluated.sort((a, b) -> Integer.compare(b.getTrustScore(), a.getTrustScore()));

        SearchResult bestResult = null;
        for (EvaluatedSource eval : evaluated) {
            if (eval.getTrustScore() >= 5) {
                bestResult = eval.getSearchResult();
                System.out.println("Selected: " + bestResult.getTitle() + " (Score: " + eval.getTrustScore() + "/10)");
                break;
            }
        }

        if (bestResult == null) {
            bestResult = evaluated.get(0).getSearchResult();
            System.out.println("Selected low-trust source: " + bestResult.getTitle() + " (Score: " + evaluated.get(0).getTrustScore() + "/10)");
        }

        visitedUrls.add(bestResult.getUrl());
        System.out.println("Selected: " + bestResult.getTitle());

        return "SEARCH: " + searchQuery + "\nSCRAPE: " + bestResult.getUrl();
    }

    private String observe(String action) {
        String[] lines = action.split("\n");
        String url = null;

        for (String line : lines) {
            if (line.startsWith("SCRAPE: ")) {
                url = line.substring(8);
                break;
            }
        }

        if (url == null) {
            return "No URL to scrape";
        }

        String content = scraper.scrape(url);
        return content;
    }

    private boolean shouldStop(String topic, int iteration) throws IOException {
        if (iteration >= maxIterations) {
            return true;
        }

        if (findings.size() < 3) {
            return false;
        }

        String prompt = String.format(
                "Topic: %s\nFindings collected: %d\n\n" +
                        "Do we have enough information to answer the research topic comprehensively? " +
                        "Answer only 'YES' or 'NO'.",
                topic, findings.size()
        );

        String decision = openAI.chat(prompt, "You are evaluating research completeness.");
        return decision.trim().toUpperCase().startsWith("YES");
    }

    private String generateReport(String topic) throws IOException {
        StringBuilder allFindings = new StringBuilder();
        allFindings.append("Research Topic: ").append(topic).append("\n\n");
        allFindings.append("Sources analyzed: ").append(visitedUrls.size()).append("\n\n");

        allFindings.append("Key Findings:\n");
        for (Map.Entry<String, String> entry : findings.entrySet()) {
            allFindings.append("\n").append(entry.getKey()).append(":\n");
            allFindings.append(entry.getValue()).append("\n");
        }

        String prompt = String.format(
                "Based on the following research findings, create a comprehensive, well-structured report:\n\n%s\n\n" +
                        "Create a report with:\n" +
                        "1. Executive Summary\n" +
                        "2. Main Findings (organized by themes)\n" +
                        "3. Key Insights\n" +
                        "4. Conclusion",
                allFindings.toString()
        );

        return openAI.chat(prompt, "You are a professional research report writer.");
    }


    public Set<String> getVisitedUrls() {
        return new HashSet<>(visitedUrls);
    }
}
