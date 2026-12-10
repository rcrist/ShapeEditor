package tutorial.rac.shapeeditor.themes;

import java.util.Objects;

public enum Theme {
    BLACKY("Blacky", "blacky.css"),
    WINTER_DARK("Winter Dark", "winter-dark.css"),
    GITHUB_DARK_TRITANOPIA("GitHub Dark Tritanopia", "github-dark-tritanopia.css"),
    AUTUMN("Autumn", "autumn.css"),
    GITHUB_DARK_COLORBLIND("GitHub Dark Colorblind", "github-dark-colorblind.css"),
    GITHUB_LIGHT_COLORBLIND("GitHub Light Colorblind", "github-light-colorblind.css"),
    GITHUB_LIGHT_TRITANOPIA("GitHub Light Tritanopia", "github-light-tritanopia.css"),
    GITHUB_SOFT_DARK("GitHub Soft Dark", "github-soft-dark.css"),
    NAVY_DARK("Navy Dark", "navy-dark.css"),
    NEWS("News", "news.css"),
    SUMMER_DARK("Summer Dark", "summer-dark.css");

    private final String label;
    private final String stylesheetName;

    Theme(String label, String stylesheetName) {
        this.label = label;
        this.stylesheetName = stylesheetName;
    }

    public String stylesheetUrl() {
        return Objects.requireNonNull(Theme.class.getResource(stylesheetName),
                "Missing theme stylesheet: " + stylesheetName).toExternalForm();
    }

    @Override
    public String toString() {
        return label;
    }
}
