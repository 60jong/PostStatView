package site._60jong.poststatview;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.ResourceAccessException;
import site._60jong.poststatview.service.velog.stat.VelogRestTemplate;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class VelogStatApiTest {

    private static final String PATH = "/api/v2/velog-stat/view";

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private VelogRestTemplate velogRestTemplate;

    @Test
    void 같은_사용자는_테마가_달라도_velog를_한_번만_조회한다() throws Exception {
        JsonNode data = new ObjectMapper().readTree(
                "{\"userTags\":{\"posts_count\":0,\"tags\":[]},\"posts\":[]}");
        when(velogRestTemplate.query(anyString(), anyMap())).thenReturn(data);

        mockMvc.perform(get(PATH).param("username", "cached")).andExpect(status().isOk());
        mockMvc.perform(get(PATH).param("username", "cached").param("theme", "nord")).andExpect(status().isOk());

        verify(velogRestTemplate, times(2)).query(anyString(), anyMap()); // userTags 1번 + posts 1번
    }

    @Test
    void velog_조회에_실패하면_캐시되지_않는_오류_이미지를_준다() throws Exception {
        when(velogRestTemplate.query(anyString(), anyMap())).thenThrow(new ResourceAccessException("timeout"));

        for (int i = 0; i < 2; i++) {
            mockMvc.perform(get(PATH).param("username", "broken"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith("image/svg+xml"))
                    .andExpect(header().string("Cache-Control", "no-cache"))
                    .andExpect(content().string(containsString("<svg")));
        }

        verify(velogRestTemplate, times(2)).query(anyString(), anyMap()); // 실패는 캐시하지 않는다
    }
}
