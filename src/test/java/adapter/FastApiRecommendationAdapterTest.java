package adapter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import service.port.MovieRecommendation;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FastApiRecommendationAdapterTest {

    @Mock
    private HttpClient mockHttpClient;

    @Mock
    private HttpResponse<String> mockResponse;

    private FastApiRecommendationAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new FastApiRecommendationAdapter(mockHttpClient, "http://localhost:8000");
    }

    @Test
    @SuppressWarnings("unchecked")
    void getRecommendationsForUser_when200Ok_parsesJsonIntoDomainDtos() throws Exception {
        String jsonBody = """
                {
                  "user_id": 7,
                  "recommendations": [
                    {"movie_id": "M001", "title": "Dune: Part Two", "genre": "Sci-Fi", "match_score": 0.95},
                    {"movie_id": "M002", "title": "Oppenheimer", "genre": "Drama", "match_score": 0.91}
                  ]
                }
                """;

        when(mockResponse.statusCode()).thenReturn(200);
        when(mockResponse.body()).thenReturn(jsonBody);
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(mockResponse);

        List<MovieRecommendation> result = adapter.getRecommendationsForUser(7);

        assertEquals(2, result.size());
        assertEquals("M001", result.get(0).movieId());
        assertEquals("Dune: Part Two", result.get(0).title());
        assertEquals("Sci-Fi", result.get(0).genre());
        assertEquals(0.95, result.get(0).matchScore(), 0.001);
        verify(mockHttpClient, times(1)).send(any(HttpRequest.class), any());
    }

    @Test
    @SuppressWarnings("unchecked")
    void getRecommendationsForUser_whenServerReturns500_returnsFallbackGracefully() throws Exception {
        when(mockResponse.statusCode()).thenReturn(500);
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(mockResponse);

        List<MovieRecommendation> result = adapter.getRecommendationsForUser(7);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @SuppressWarnings("unchecked")
    void getRecommendationsForUser_whenNetworkFails_returnsFallbackGracefully() throws Exception {
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenThrow(new IOException("Connection refused"));

        List<MovieRecommendation> result = adapter.getRecommendationsForUser(7);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
