package com.yusuf.qa.search;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.Locale;

public final class SearchQuery {
    private static final Locale TURKISH = Locale.forLanguageTag("tr");

    private SearchQuery() { }

    /**
     * Compares the single q parameter after UTF-8 form decoding.
     * Missing, malformed and duplicate q parameters do not match.
     */
    public static boolean matchesUrl(String url, String expected) {
        if (url == null || expected == null) return false;
        try {
            String rawQuery = URI.create(url).getRawQuery();
            if (rawQuery == null) return false;
            String value = null;
            for (String parameter : rawQuery.split("&", -1)) {
                String[] pair = parameter.split("=", 2);
                if (!"q".equals(pair[0])) continue;
                if (pair.length != 2 || value != null) return false;
                value = URLDecoder.decode(pair[1], StandardCharsets.UTF_8);
            }
            return expected.equals(value);
        } catch (IllegalArgumentException invalidUrl) {
            return false;
        }
    }

    /**
     * Headings can add result counts and change case, but must preserve
     * Turkish characters. Canonically equivalent Unicode is accepted.
     */
    public static boolean headingContains(String heading, String expected) {
        return heading != null && expected != null && !expected.isBlank()
                && normalized(heading).contains(normalized(expected));
    }

    private static String normalized(String value) {
        return Normalizer.normalize(value, Normalizer.Form.NFC).toLowerCase(TURKISH);
    }
}
