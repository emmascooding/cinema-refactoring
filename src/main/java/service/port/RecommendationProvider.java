package service.port;

import java.util.List;

public interface RecommendationProvider {
    List<MovieRecommendation> getRecommendationsForUser(int userId);
}
