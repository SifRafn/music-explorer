package com.Sif.musicexplorer.service;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;

import com.Sif.musicexplorer.model.SearchResponse;
import com.Sif.musicexplorer.model.Track;
import com.fasterxml.jackson.databind.ObjectMapper;

public class ITunesApiClient {
    private static final String BASE_URL = "https://itunes.apple.com/search";

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<Track> searchSongs(String term) throws IOException, InterruptedException {
        String encodedTerm = URLEncoder.encode(term, StandardCharsets.UTF_8);
        String url = BASE_URL + "?term=" + encodedTerm + "&media=music&entity=song&limit=25";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("iTunes API returned status " + response.statusCode());
        }

        SearchResponse parsed = objectMapper.readValue(response.body(), SearchResponse.class);
        return parsed.results;
    }
}