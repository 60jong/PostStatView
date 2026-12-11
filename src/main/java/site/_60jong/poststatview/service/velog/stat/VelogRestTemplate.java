package site._60jong.poststatview.service.velog.stat;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

public class VelogRestTemplate {

    private final String VELOG_GRAPHQL_URL;

    private final RestTemplate restTemplate;

    public VelogRestTemplate(String url, RestTemplate restTemplate) {
        this.VELOG_GRAPHQL_URL = url;
        this.restTemplate = restTemplate;
    }

    /**
     * input 변수 하나를 받는 query를 실행하고 data 노드를 반환
     */
    public JsonNode query(String query, Map<String, Object> input) {
        JsonNode body = restTemplate.postForObject(VELOG_GRAPHQL_URL,
                                                   Map.of("query", query, "variables", Map.of("input", input)),
                                                   JsonNode.class);

        // velog v3는 요청이 실패해도 200에 빈 본문을 줄 수 있다
        if (body == null || body.has("errors") || !body.hasNonNull("data")) {
            throw new IllegalStateException("Velog GraphQL request failed: " + body);
        }

        return body.get("data");
    }
}
