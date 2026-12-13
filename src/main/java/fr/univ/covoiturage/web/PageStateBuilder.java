package fr.univ.covoiturage.web;

public final class PageStateBuilder {
    private PageStateBuilder() {
    }

    public static String emptyState(String icon, String title, String body) {
        return emptyState(icon, title, body, "", "");
    }

    public static String emptyState(String icon, String title, String body, String actionHref, String actionLabel) {
        StringBuilder state = new StringBuilder();
        state.append("<section class=\"empty-state\" role=\"status\">");
        state.append("<span class=\"empty-state__icon\" aria-hidden=\"true\">");
        state.append("<i class=\"ph ").append(HtmlEscaper.escape(icon)).append("\"></i>");
        state.append("</span>");
        state.append("<div class=\"empty-state__content\">");
        state.append("<h2>").append(HtmlEscaper.escape(title)).append("</h2>");
        state.append("<p>").append(HtmlEscaper.escape(body)).append("</p>");
        state.append("</div>");

        if (!isBlank(actionHref) && !isBlank(actionLabel)) {
            state.append("<a class=\"button button--secondary\" href=\"")
                    .append(HtmlEscaper.escape(actionHref))
                    .append("\">")
                    .append(HtmlEscaper.escape(actionLabel))
                    .append("</a>");
        }

        state.append("</section>");
        return state.toString();
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
