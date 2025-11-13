package org.example.web;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class WebScraper {
    private final int timeoutMs;
    private final int maxContentLength;

    public WebScraper() {
        Properties config = loadConfig();
        this.timeoutMs = Integer.parseInt(config.getProperty("scraper.timeout.ms", "10000"));
        this.maxContentLength = Integer.parseInt(config.getProperty("scraper.max.content.length", "5000"));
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


    public String scrape(String url) {
        try {
            System.out.println("Scraping: " + url);

            Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .timeout(timeoutMs)
                    .get();

            doc.select("script, style, nav, header, footer, aside, iframe, ads").remove();

            String content = extractMainContent(doc);

            content = content.replaceAll("\\s+", " ").trim();

            if (content.length() > maxContentLength) {
                content = content.substring(0, maxContentLength) + "...";
            }

            return content;

        } catch (IOException e) {
            System.err.println("Failed to scrape " + url + ": " + e.getMessage());
            return "Failed to scrape content from: " + url;
        }
    }


    private String extractMainContent(Document doc) {

        String[] selectors = {
                "article",
                "main",
                "[role=main]",
                ".content",
                ".post-content",
                ".article-content",
                "#content"
        };

        for (String selector : selectors) {
            Elements elements = doc.select(selector);
            if (!elements.isEmpty()) {
                return elements.first().text();
            }
        }


        return doc.body().text();
    }


    public String getTitle(String url) {
        try {
            Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0")
                    .timeout(timeoutMs)
                    .get();
            return doc.title();
        } catch (IOException e) {
            return "Unknown Title";
        }
    }
}
