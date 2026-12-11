package site._60jong.poststatview.service.velog.view;

import java.util.Arrays;

public enum TerminalTheme {

    //                bg         titleBar   border     text       muted      prompt     accent     bar1       bar2       bar3
    GITHUB_LIGHT("#ffffff", "#f6f8fa", "#d0d7de", "#1f2328", "#57606a", "#087f5b", "#087f5b", "#20c997", "#0969da", "#8250df"),
    GITHUB_DARK("#0d1117", "#161b22", "#30363d", "#e6edf3", "#9198a1", "#3fb950", "#3dd9ac", "#3dd9ac", "#58a6ff", "#bc8cff"),
    DRACULA("#282a36", "#21222c", "#44475a", "#f8f8f2", "#a4b1d6", "#50fa7b", "#ff79c6", "#ff79c6", "#bd93f9", "#8be9fd"),
    NORD("#2e3440", "#3b4252", "#434c5e", "#eceff4", "#aeb8cb", "#a3be8c", "#88c0d0", "#88c0d0", "#81a1c1", "#b48ead"),
    MONOKAI("#272822", "#1e1f1c", "#49483e", "#f8f8f2", "#a59f85", "#a6e22e", "#e6db74", "#f92672", "#a6e22e", "#66d9ef"),
    ONE_DARK("#282c34", "#21252b", "#3e4451", "#d7dae0", "#9da5b4", "#98c379", "#61afef", "#61afef", "#c678dd", "#e5c07b"),
    TOKYO_NIGHT("#1a1b26", "#16161e", "#292e42", "#c0caf5", "#8c94bd", "#9ece6a", "#7aa2f7", "#7aa2f7", "#bb9af7", "#7dcfff"),
    GRUVBOX_DARK("#282828", "#1d2021", "#504945", "#ebdbb2", "#a89984", "#b8bb26", "#fabd2f", "#fabd2f", "#fe8019", "#8ec07c"),
    SOLARIZED_DARK("#002b36", "#073642", "#0f4b5a", "#eee8d5", "#93a1a1", "#859900", "#2aa198", "#2aa198", "#268bd2", "#b58900"),
    SOLARIZED_LIGHT("#fdf6e3", "#eee8d5", "#ddd6c1", "#073642", "#52676f", "#5f6e00", "#1a6fa8", "#2aa198", "#268bd2", "#d33682"),
    CATPPUCCIN_MOCHA("#1e1e2e", "#181825", "#313244", "#cdd6f4", "#a6adc8", "#a6e3a1", "#cba6f7", "#cba6f7", "#89b4fa", "#f5c2e7"),
    CATPPUCCIN_LATTE("#eff1f5", "#e6e9ef", "#ccd0da", "#4c4f69", "#5c5f77", "#2f7a1f", "#8839ef", "#8839ef", "#1e66f5", "#ea76cb");

    final String background;
    final String titleBar;
    final String border;
    final String text;
    final String muted;
    final String prompt;
    final String accent;
    final String[] bars;

    TerminalTheme(String background, String titleBar, String border, String text, String muted,
                  String prompt, String accent, String bar1, String bar2, String bar3) {
        this.background = background;
        this.titleBar = titleBar;
        this.border = border;
        this.text = text;
        this.muted = muted;
        this.prompt = prompt;
        this.accent = accent;
        this.bars = new String[]{bar1, bar2, bar3};
    }

    /**
     * "tokyo-night" 형태의 이름으로 조회, 없으면 GITHUB_LIGHT
     */
    public static TerminalTheme from(String name) {
        return Arrays.stream(values())
                .filter(theme -> theme.name().replace('_', '-').equalsIgnoreCase(name))
                .findFirst()
                .orElse(GITHUB_LIGHT);
    }
}
