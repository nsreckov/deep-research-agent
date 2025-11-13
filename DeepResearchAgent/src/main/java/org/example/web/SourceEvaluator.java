package org.example.web;

import java.net.URL;
import java.util.*;

public class SourceEvaluator {

    private final Map<String, Integer> tldScores;
    private final Set<String> blacklistedDomains;

    public SourceEvaluator() {
        this.tldScores = initializeTldScores();
        this.blacklistedDomains = initializeBlacklist();
    }

    private Map<String, Integer> initializeTldScores() {
        Map<String, Integer> scores = new HashMap<>();

        scores.put(".edu", 3);
        scores.put(".ac.uk", 3);
        scores.put(".edu.au", 3);

        scores.put(".gov", 3);
        scores.put(".gov.uk", 3);
        scores.put(".gov.au", 3);
        scores.put(".gov.ca", 3);

        scores.put(".org", 2);
        scores.put(".int", 3);

        scores.put(".com", 0);
        scores.put(".net", 0);
        scores.put(".io", 0);
        scores.put(".co", 0);

        scores.put(".info", -1);
        scores.put(".biz", -1);
        scores.put(".xyz", -1);

        return scores;
    }
    private Set<String> initializeBlacklist() {
        Set<String> blacklist = new HashSet<>();

        blacklist.add("facebook.com");
        blacklist.add("twitter.com");
        blacklist.add("x.com");
        blacklist.add("reddit.com");
        blacklist.add("instagram.com");
        blacklist.add("tiktok.com");
        blacklist.add("pinterest.com");
        blacklist.add("youtube.com");
        blacklist.add("quora.com");

        return blacklist;
    }

    public int evaluate(String url) {
        int score = 5;

        String domain = extractDomain(url);


        if (blacklistedDomains.contains(domain)) {
            return 2;
        }

        for (Map.Entry<String, Integer> entry : tldScores.entrySet()) {
            if (domain.endsWith(entry.getKey())) {
                score += entry.getValue();
                break;
            }
        }

        if (url.startsWith("https://")) {
            score += 1;
        }

        return Math.min(score, 10);
    }

    private String extractDomain(String url) {
        try {
            URL urlObj = new URL(url);
            String host = urlObj.getHost();
            if (host.startsWith("www.")) {
                host = host.substring(4);
            }
            return host;
        } catch (Exception e) {
            try {
                String temp = url.substring(url.indexOf("//") + 2);
                int slashIndex = temp.indexOf("/");
                String host = slashIndex > 0 ? temp.substring(0, slashIndex) : temp;
                if (host.startsWith("www.")) {
                    host = host.substring(4);
                }
                return host;
            } catch (Exception ex) {
                return url;
            }
        }
    }
    

}
