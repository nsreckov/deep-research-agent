package org.example.web;

import org.example.google.SearchResult;

public class EvaluatedSource {
    private final SearchResult searchResult;
    private final int trustScore;

    public EvaluatedSource(SearchResult searchResult, int trustScore) {
        this.searchResult = searchResult;
        this.trustScore = trustScore;
    }

    public SearchResult getSearchResult() {
        return searchResult;
    }

    public int getTrustScore() {
        return trustScore;
    }

    @Override
    public String toString() {
        return "EvaluatedSource{" +
                "url=" + searchResult.getUrl() +
                ", trustScore=" + trustScore +
                '}';
    }
}
