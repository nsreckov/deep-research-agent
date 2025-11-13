package org.example;
import org.example.agent.ResearchAgent;
import org.example.google.GoogleSearchService;
import org.example.llm.OpenAiService;
import org.example.web.WebScraper;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        System.out.println("Deep Research Agent v1.0");
        System.out.println("=" .repeat(60) + "\n");

        try {
            OpenAiService openAI = new OpenAiService();
            GoogleSearchService searchService = new GoogleSearchService();
            WebScraper scraper = new WebScraper();

            ResearchAgent agent = new ResearchAgent(openAI, searchService, scraper);

            Scanner scanner = new Scanner(System.in);
            System.out.print("Enter your research topic: ");
            String topic = scanner.nextLine();

            if (topic.trim().isEmpty()) {
                topic = "What are AI agents and how do they work?";
                System.out.println("Using default topic: " + topic);
            }

            String report = agent.research(topic);

            System.out.println(report);

            System.out.println("\n\nSources Consulted:");
            int i = 1;
            for (String url : agent.getVisitedUrls()) {
                System.out.println(i++ + ". " + url);
            }

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}