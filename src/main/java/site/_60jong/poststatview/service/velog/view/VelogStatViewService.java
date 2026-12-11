package site._60jong.poststatview.service.velog.view;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import site._60jong.poststatview.service.velog.stat.VelogStatServiceV2;
import site._60jong.poststatview.service.velog.stat.VelogStatServiceV2.UserTags;

@RequiredArgsConstructor
@Service
public class VelogStatViewService {

    private static final int MAX_TAGS = 5;

    private final VelogStatServiceV2 statService;
    private final SvgStatViewRenderer viewRenderer;

    public String getStatView(final String username, final boolean showVisitors, final int tagSize, final String theme) {
        UserTags userTags = statService.findUserTags(username);
        Long views = showVisitors ? statService.findTotalViews(username) : null;

        VelogStatViewParam param = new VelogStatViewParam(
                username,
                userTags.postsCount(),
                views,
                userTags.tags().stream()
                        .limit(Math.max(0, Math.min(tagSize, MAX_TAGS)))
                        .toList(),
                TerminalTheme.from(theme)
        );

        return viewRenderer.render(param);
    }

    public String getErrorView(final String username, final String theme) {
        return viewRenderer.renderError(username, TerminalTheme.from(theme));
    }
}
