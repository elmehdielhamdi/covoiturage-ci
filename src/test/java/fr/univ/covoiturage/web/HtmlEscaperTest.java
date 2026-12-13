package fr.univ.covoiturage.web;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class HtmlEscaperTest {
    @Test
    void escapesHtmlSpecialCharacters() {
        assertEquals("&lt;tag attr=&quot;value&quot;&gt;Tom &amp; Jerry&#39;s&lt;/tag&gt;",
                HtmlEscaper.escape("<tag attr=\"value\">Tom & Jerry's</tag>"));
    }

    @Test
    void returnsEmptyStringForNull() {
        assertEquals("", HtmlEscaper.escape(null));
    }

    @Test
    void leavesPlainTextUnchanged() {
        assertEquals("Plain text", HtmlEscaper.escape("Plain text"));
    }
}
