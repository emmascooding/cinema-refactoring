package adapter;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import service.port.MovieRecommendation;
import service.port.RecommendationProvider;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

public class FastApiRecommendationAdapter implements RecommendationProvider {

    private static final Logger LOGGER = Logger.getLogger(FastApiRecommendationAdapter.class.getName());
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(2);

    private final HttpClient httpClient;
    private final String baseUrl;
    private final ObjectMapper objectMapper;

    public FastApiRecommendationAdapter(HttpClient httpClient, String baseUrl) {
        this(httpClient, baseUrl, new ObjectMapper());
    }

    public FastApiRecommendationAdapter(HttpClient httpClient, String baseUrl, ObjectMapper objectMapper) {
        this.httpClient = Objects.requireNonNull(httpClient, "httpClient must not be null");
        this.baseUrl = Objects.requireNonNull(baseUrl, "baseUrl must not be null").replaceAll("/+$", "");
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper must not be null");
    }

    @Override
    public List<MovieRecommendation> getRecommendationsForUser(int userId) {
        String endpoint = baseUrl + "/recommendations/" + userId;
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(endpoint))
                .timeout(REQUEST_TIMEOUT)
                .header("Accept", "application/json")
                .GET()
                .build();

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                LOGGER.log(Level.WARNING, "FastAPI returned HTTP {0} for user {1}; using fallback.",
                        new Object[]{response.statusCode(), userId});
                return fallbackRecommendations();
            }

            FastApiRecommendationPayload payload =
                    objectMapper.readValue(response.body(), FastApiRecommendationPayload.class);

            if (payload == null || payload.recommendations == null) {
                return fallbackRecommendations();
            }

            return payload.recommendations.stream()
                    .map(item -> new MovieRecommendation(
                            item.movieId,
                            item.title,
                            item.genre,
                            item.matchScore
                    ))
                    .toList();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOGGER.log(Level.WARNING, "FastAPI request interrupted; returning fallback.", e);
            return fallbackRecommendations();
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "FastAPI unreachable at " + endpoint + "; returning fallback.", e);
            return fallbackRecommendations();
        }
    }

    private List<MovieRecommendation> fallbackRecommendations() {
        // Safe degraded response so UI still renders cleanly if Python service is down
        return List.of();
    }

    // --- Internal JSON Schema DTOs (Encapsulated inside Adapter) ---

    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class FastApiRecommendationPayload {
        @JsonProperty("user_id")
        public int userId;

        @JsonProperty("recommendations")
        public List<FastApiMovieItem> recommendations;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class FastApiMovieItem {
        @JsonProperty("movie_id")
        public String movieId;

        @JsonProperty("title")
        public String title;

        @JsonProperty("genre")
        public String genre;

        @JsonProperty("match_score")
        public double matchScore;
    }
}
