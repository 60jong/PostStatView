package site._60jong.poststatview;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import site._60jong.poststatview.service.velog.stat.VelogRestTemplate;
import site._60jong.poststatview.service.velog.stat.VelogStatServiceV2;
import site._60jong.poststatview.service.velog.view.SvgStatViewRenderer;
import site._60jong.poststatview.service.velog.view.VelogStatViewService;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class VelogStatViewTest {

    private static final String URL = "http://velog.test/graphql";

    private final RestTemplate restTemplate = new RestTemplate();
    private final MockRestServiceServer server = MockRestServiceServer.createServer(restTemplate);
    private final VelogStatViewService viewService = new VelogStatViewService(
            new VelogStatServiceV2(new VelogRestTemplate(URL, restTemplate)), new SvgStatViewRenderer());

    @Test
    void 조회수를_모든_페이지에서_합산하고_태그는_많은_순으로_자른다() {
        respondTags("{\"name\":\"web\",\"posts_count\":2},{\"name\":\"Java\",\"posts_count\":9},{\"name\":\"jsp\",\"posts_count\":1}");
        respondPosts(0, 50);
        server.expect(requestTo(URL))
                .andExpect(jsonPath("$.variables.input.cursor").value("id49"))
                .andRespond(withSuccess(posts(50, 3), MediaType.APPLICATION_JSON));

        String svg = viewService.getStatView("tester", true, 2, "dracula");

        server.verify();
        assertTrue(svg.contains(">1,060<")); // 53개 * 20
        assertTrue(svg.indexOf(">Java<") < svg.indexOf(">web<"));
        assertFalse(svg.contains(">jsp<"));
        assertTrue(svg.contains("#282a36"));
    }

    @Test
    void 조회수를_숨기면_게시글을_조회하지_않는다() {
        respondTags("{\"name\":\"Java\",\"posts_count\":9}");

        String svg = viewService.getStatView("tester", false, 3, "unknown-theme");

        server.verify();
        assertFalse(svg.contains(">views<"));
        assertTrue(svg.contains("height=\"148\""));
        assertTrue(svg.contains("#ffffff"));
    }

    @Test
    void 사용자_입력은_이스케이프하고_긴_이름은_줄인다() throws Exception {
        respondTags("{\"name\":\"<script>\",\"posts_count\":2},{\"name\":\"" + "한".repeat(40) + "\",\"posts_count\":1}");

        String svg = viewService.getStatView("\"><script>alert(1)</script>", false, 9, null);

        assertFalse(svg.contains("<script>"));
        assertTrue(svg.contains("…"));
        DocumentBuilderFactory.newInstance().newDocumentBuilder()
                .parse(new ByteArrayInputStream(svg.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void 없는_사용자는_404() {
        server.expect(requestTo(URL)).andRespond(withStatus(HttpStatus.NOT_FOUND));

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> viewService.getStatView("nobody", true, 3, null));

        assertEquals(HttpStatus.NOT_FOUND, e.getStatus());
    }

    @Test
    void 빈_응답은_실패로_처리한다() {
        server.expect(requestTo(URL)).andRespond(withSuccess());

        assertThrows(IllegalStateException.class, () -> viewService.getStatView("tester", true, 3, null));
    }

    private void respondTags(String tags) {
        server.expect(requestTo(URL)).andRespond(withSuccess(
                "{\"data\":{\"userTags\":{\"posts_count\":53,\"tags\":[" + tags + "]}}}", MediaType.APPLICATION_JSON));
    }

    private void respondPosts(int from, int size) {
        server.expect(requestTo(URL)).andRespond(withSuccess(posts(from, size), MediaType.APPLICATION_JSON));
    }

    private String posts(int from, int size) {
        return IntStream.range(from, from + size)
                .mapToObj(i -> "{\"id\":\"id" + i + "\",\"views\":20}")
                .collect(Collectors.joining(",", "{\"data\":{\"posts\":[", "]}}"));
    }
}
