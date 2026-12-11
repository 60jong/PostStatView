package site._60jong.poststatview.web.api;

import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import site._60jong.poststatview.service.velog.view.VelogStatViewService;

import java.time.Duration;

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
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(Duration.ofHours(1)))
                .body(statViewService.getStatView(username, showVisitors, tags, theme));
    }
}
