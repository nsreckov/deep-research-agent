package org.example.google;

import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.customsearch.v1.CustomSearchAPI;
import com.google.api.services.customsearch.v1.model.Result;
import com.google.api.services.customsearch.v1.model.Search;

import java.io.IOException;
import java.io.InputStream;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class GoogleSearchService implements SearchService{
    private final String apiKey;
    private final String searchEngineId;
    private final CustomSearchAPI customSearch;

    public GoogleSearchService() {
        Properties prop = loadProperties();
        this.apiKey = prop.getProperty("google.api.key");
        this.searchEngineId = prop.getProperty("google.search.engine.id");

        try {
            this.customSearch = new CustomSearchAPI.Builder(
                    GoogleNetHttpTransport.newTrustedTransport(),
                    GsonFactory.getDefaultInstance(),
                    null
            ).setApplicationName("DeepResearchAgent").build();
        } catch (GeneralSecurityException | IOException e) {
            throw new RuntimeException("Failed to initialize Google Search", e);
        }
    }

    private Properties loadProperties() {
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("config.properties")) {
            Properties prop = new Properties();
            prop.load(input);
            return prop;
        } catch (IOException e) {
            throw new RuntimeException("Could not load config.properties", e);
        }
    }

    @Override
    public List<SearchResult> search(String query, int maxResults) throws IOException {
        List<SearchResult> results = new ArrayList<>();

        try {
            CustomSearchAPI.Cse.List list = customSearch.cse().list()
                    .setKey(apiKey)
                    .setCx(searchEngineId)
                    .setQ(query)
                    .setNum((int) Math.min(maxResults, 10));

            Search searchResults = list.execute();

            if (searchResults.getItems() != null) {
                for (Result item : searchResults.getItems()) {
                    results.add(new SearchResult(
                            item.getTitle(),
                            item.getLink(),
                            item.getSnippet()
                    ));
                }
            }

        } catch (IOException e) {
            System.err.println("Search error: " + e.getMessage());
            throw e;
        }

        return results;
    }
}
