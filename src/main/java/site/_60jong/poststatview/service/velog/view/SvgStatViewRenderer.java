package site._60jong.poststatview.service.velog.view;

import org.springframework.stereotype.Component;
import org.springframework.web.util.HtmlUtils;
import site._60jong.poststatview.service.velog.stat.VelogStatServiceV2.TagCount;

import java.util.List;
import java.util.Locale;

@Component
public class SvgStatViewRenderer {

    private static final int WIDTH = 480;
    private static final int PADDING = 20;
    private static final int FONT_SIZE = 14;
    private static final int TITLE_FONT_SIZE = 12;
    private static final int TITLE_MAX_WIDTH = 328;
    private static final int LABEL_MAX_WIDTH = 160;
    private static final int MIN_VALUE_X = 110;
    private static final int GAP_AFTER_LABEL = 16;
    private static final int GAP_AFTER_BAR = 12;
    private static final int MIN_BAR_WIDTH = 4;
    private static final int ROW_HEIGHT = 24;
    private static final int FIRST_STAT_Y = 98;
    private static final String COMMAND = " velog stats ";

    public String render(VelogStatViewParam param) {
        TerminalTheme theme = param.theme();
        List<TagCount> tags = param.tags();
        List<String> names = tags.stream()
                .map(tag -> fit(tag.name(), LABEL_MAX_WIDTH, FONT_SIZE))
                .toList();

        // 1. 레이아웃 계산
        double labelWidth = names.stream().mapToDouble(name -> width(name, FONT_SIZE)).max().orElse(0);
        int valueX = (int) Math.ceil(Math.max(MIN_VALUE_X, PADDING + labelWidth + GAP_AFTER_LABEL));
        double countWidth = tags.stream().mapToDouble(tag -> width(comma(tag.count()), FONT_SIZE)).max().orElse(0);
        double barMaxWidth = WIDTH - PADDING - valueX - GAP_AFTER_BAR - countWidth;
        int maxCount = Math.max(1, tags.stream().mapToInt(TagCount::count).max().orElse(0));

        int lastStatY = param.views() == null ? FIRST_STAT_Y : FIRST_STAT_Y + ROW_HEIGHT;
        int firstTagY = lastStatY + 28;
        int height = (tags.isEmpty() ? lastStatY : firstTagY + (tags.size() - 1) * ROW_HEIGHT) + 22;

        // 2. 줄 단위 렌더링
        StringBuilder rows = new StringBuilder(statRow("posts", comma(param.posts()), FIRST_STAT_Y, valueX, theme.text, theme));
        if (param.views() != null) {
            rows.append(statRow("views", comma(param.views()), lastStatY, valueX, theme.accent, theme));
        }
        for (int i = 0; i < tags.size(); i++) {
            int y = firstTagY + i * ROW_HEIGHT;
            int barWidth = (int) Math.max(MIN_BAR_WIDTH, Math.round(barMaxWidth * tags.get(i).count() / maxCount));

            rows.append("""
                    <text x="%d" y="%d" fill="%s">%s</text>
                    <rect x="%d" y="%d" width="%d" height="10" rx="2" fill="%s"/>
                    <text x="%d" y="%d" fill="%s">%s</text>
                    """.formatted(
                    PADDING, y, theme.muted, escape(names.get(i)),
                    valueX, y - 10, barWidth, theme.bars[i % theme.bars.length],
                    valueX + barWidth + GAP_AFTER_BAR, y, theme.text, comma(tags.get(i).count())));
        }

        // 3. SVG 템플릿에 데이터 삽입
        String username = param.username();
        String label = "%s의 velog 통계: 게시글 %s개".formatted(username, comma(param.posts()))
                + (param.views() == null ? "" : ", 총 조회수 " + comma(param.views()));

        return frame(username, theme, height, label, rows.toString());
    }

    /**
     * velog 조회에 실패했을 때 보여줄 이미지
     */
    public String renderError(String username, TerminalTheme theme) {
        String row = """
                <text x="%d" y="%d" fill="%s">불러올 수 없습니다. 잠시 후 다시 시도해 주세요.</text>
                """.formatted(PADDING, FIRST_STAT_Y, theme.muted);

        return frame(username, theme, FIRST_STAT_Y + 22, username + "의 velog 통계를 불러올 수 없습니다", row);
    }

    private String frame(String username, TerminalTheme theme, int height, String label, String rows) {
        return """
                <svg width="%d" height="%d" viewBox="0 0 %d %d" role="img" aria-label="%s" xmlns="http://www.w3.org/2000/svg" font-family="ui-monospace, SFMono-Regular, Menlo, Consolas, monospace">
                <rect x="0.5" y="0.5" width="%d" height="%d" rx="10" fill="%s" stroke="%s"/>
                <path d="M1 36 V11 Q1 1 11 1 H469 Q479 1 479 11 V36 Z" fill="%s"/>
                <line x1="1" y1="36" x2="479" y2="36" stroke="%s"/>
                <circle cx="20" cy="18" r="5" fill="#ff5f57"/>
                <circle cx="38" cy="18" r="5" fill="#febc2e"/>
                <circle cx="56" cy="18" r="5" fill="#28c840"/>
                <text x="240" y="22" font-size="%d" text-anchor="middle" fill="%s">%s</text>
                <g font-size="%d">
                <text x="%d" y="66" fill="%s"><tspan fill="%s">$</tspan>%s%s</text>
                %s</g>
                </svg>
                """.formatted(
                WIDTH, height, WIDTH, height, escape(label),
                WIDTH - 1, height - 1, theme.background, theme.border,
                theme.titleBar,
                theme.border,
                TITLE_FONT_SIZE, theme.muted, escape(fit("velog.io/@" + username, TITLE_MAX_WIDTH, TITLE_FONT_SIZE)),
                FONT_SIZE,
                PADDING, theme.text, theme.prompt, COMMAND,
                escape(fit(username, WIDTH - 2 * PADDING - width("$" + COMMAND, FONT_SIZE), FONT_SIZE)),
                rows);
    }

    private String statRow(String name, String value, int y, int valueX, String valueColor, TerminalTheme theme) {
        return """
                <text x="%d" y="%d" fill="%s">%s</text>
                <text x="%d" y="%d" font-weight="700" fill="%s">%s</text>
                """.formatted(PADDING, y, theme.muted, name, valueX, y, valueColor, value);
    }

    // 고정폭 기준 글자 폭: 한글·CJK·이모지는 1em, 나머지는 0.61em
    private static double width(String text, int fontSize) {
        return text.codePoints()
                .mapToDouble(code -> (code >= 0x1100 && code <= 0x11ff) || code >= 0x2e80 ? 1 : 0.61)
                .sum() * fontSize;
    }

    private static String fit(String text, double maxWidth, int fontSize) {
        if (width(text, fontSize) <= maxWidth) {
            return text;
        }
        int end = text.length();
        while (end > 0 && width(text.substring(0, end) + "…", fontSize) > maxWidth) {
            end = text.offsetByCodePoints(end, -1);
        }
        return text.substring(0, end) + "…";
    }

    private static String comma(long number) {
        return String.format(Locale.US, "%,d", number);
    }

    private static String escape(String text) {
        return HtmlUtils.htmlEscape(text, "UTF-8");
    }
}
