package org.example.google;

import java.io.IOException;
import java.util.List;

public interface SearchService {
    List<SearchResult> search(String query, int maxResults) throws IOException;
}
