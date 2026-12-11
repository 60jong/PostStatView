package site._60jong.poststatview.service.velog.stat;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@Service
public class VelogStatServiceV2 {

    private static final int PAGE_SIZE = 50; // velog가 허용하는 최대 크기

    private static final String USER_TAGS_QUERY =
            "query UserTags($input: UserTagsInput!) { userTags(input: $input) { posts_count tags { name posts_count } } }";

    private static final String POSTS_QUERY =
            "query Posts($input: GetPostsInput!) { posts(input: $input) { id views } }";

    private final VelogRestTemplate velogRestTemplate;

    /**
     * 유저의 게시글 수와 태그별 게시글 수(많은 순)를 조회
     */
    @Cacheable("userTags")
    public UserTags findUserTags(final String username) {
        final JsonNode userTags;
        try {
            userTags = velogRestTemplate.query(USER_TAGS_QUERY, Map.of("username", username)).get("userTags");
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + username);
        }

        List<TagCount> tags = new ArrayList<>();
        for (JsonNode tag : userTags.get("tags")) {
            tags.add(new TagCount(tag.get("name").asText(), tag.get("posts_count").asInt()));
        }
        tags.sort(Comparator.comparingInt(TagCount::count).reversed().thenComparing(TagCount::name));

        return new UserTags(userTags.get("posts_count").asInt(), tags);
    }

    /**
     * 유저의 모든 게시글 조회수 총합을 조회
     */
    @Cacheable("totalViews")
    public long findTotalViews(final String username) {
        Map<String, Object> input = new HashMap<>();
        input.put("username", username);
        input.put("limit", PAGE_SIZE);

        long total = 0;
        JsonNode posts;
        do {
            posts = velogRestTemplate.query(POSTS_QUERY, input).get("posts");
            for (JsonNode post : posts) {
                total += post.path("views").asLong();
            }
            if (!posts.isEmpty()) {
                input.put("cursor", posts.get(posts.size() - 1).get("id").asText());
            }
        } while (posts.size() == PAGE_SIZE);

        return total;
    }

    public record UserTags(int postsCount, List<TagCount> tags) {}

    public record TagCount(String name, int count) {}
}
