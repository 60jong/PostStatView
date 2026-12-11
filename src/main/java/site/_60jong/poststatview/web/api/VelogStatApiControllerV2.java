package site._60jong.poststatview.web.api;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientException;
import site._60jong.poststatview.service.velog.view.VelogStatViewService;

import java.time.Duration;

@Slf4j
@RequiredArgsConstructor
@RequestMapping("/api/v2/velog-stat")
@RestController
public class VelogStatApiControllerV2 {

    private final VelogStatViewService statViewService;

    @GetMapping(value = "/view",
                produces = "image/svg+xml")
    public ResponseEntity<String> getVelogStatView(
            final @RequestParam String username,
            final @RequestParam(name = "show_visitors", defaultValue = "true") boolean showVisitors,
            final @RequestParam(defaultValue = "3") int tags,
            final @RequestParam(defaultValue = "github-light") String theme
    ) {
        try {
            return ResponseEntity.ok()
                    .cacheControl(CacheControl.maxAge(Duration.ofHours(1)))
                    .body(statViewService.getStatView(username, showVisitors, tags, theme));
        } catch (RestClientException | IllegalStateException e) {
            log.warn("Failed to fetch velog stats. username={}", username, e);

            // GitHub 이미지 프록시는 오류 상태 코드의 이미지를 보여주지 않으므로 200으로, 캐시되지 않게 응답한다
            return ResponseEntity.ok()
                    .cacheControl(CacheControl.noCache())
                    .body(statViewService.getErrorView(username, theme));
        }
    }
}
