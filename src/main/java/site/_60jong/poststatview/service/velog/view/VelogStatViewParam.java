package site._60jong.poststatview.service.velog.view;

import site._60jong.poststatview.service.velog.stat.VelogStatServiceV2.TagCount;

import java.util.List;

public record VelogStatViewParam(
        String username,
        int posts,
        Long views, // null이면 조회수 줄을 그리지 않는다
        List<TagCount> tags,
        TerminalTheme theme
) {}
