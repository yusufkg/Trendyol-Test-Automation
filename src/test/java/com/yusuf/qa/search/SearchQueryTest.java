package com.yusuf.qa.search;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SearchQueryTest {
    private static final String SEARCH = "https://www.trendyol.com/sr?";

    @Test
    public void decodesTurkishCharactersAsUtf8() {
        assertTrue(SearchQuery.matchesUrl(SEARCH + "q=%C3%A7anta", "çanta"));
        assertTrue(SearchQuery.matchesUrl(SEARCH + "q=g%C3%B6zl%C3%BCk", "gözlük"));
        assertTrue(SearchQuery.matchesUrl(SEARCH + "q=%C5%9Farj%20cihaz%C4%B1", "şarj cihazı"));
    }

    @Test
    public void acceptsBothSpaceEncodingsAndIgnoresOtherParameters() {
        assertTrue(SearchQuery.matchesUrl(SEARCH + "pi=2&q=%C5%9Farj+cihaz%C4%B1&sst=0", "şarj cihazı"));
        assertTrue(SearchQuery.matchesUrl(SEARCH + "q=%C5%9Farj%20cihaz%C4%B1", "şarj cihazı"));
        assertTrue(SearchQuery.matchesUrl(SEARCH + "q=C%2B%2B", "C++"));
    }

    @Test
    public void rejectsCorruptedOrIncorrectQueries() {
        assertFalse(SearchQuery.matchesUrl(SEARCH + "q=gozluk", "gözlük"));
        assertFalse(SearchQuery.matchesUrl(SEARCH + "q=%25C3%25A7anta", "çanta"));
        assertFalse(SearchQuery.matchesUrl(SEARCH + "q=klavye", "mouse"));
        assertFalse(SearchQuery.matchesUrl(SEARCH + "q=%ZZ", "çanta"));
    }

    @Test
    public void rejectsMissingAndAmbiguousQueryParameters() {
        assertFalse(SearchQuery.matchesUrl(SEARCH + "search=klavye", "klavye"));
        assertFalse(SearchQuery.matchesUrl(SEARCH + "q=klavye&q=mouse", "klavye"));
        assertFalse(SearchQuery.matchesUrl(SEARCH + "q=klavye&q=klavye", "klavye"));
        assertFalse(SearchQuery.matchesUrl(SEARCH + "other=q%3Dklavye#q=klavye", "klavye"));
        assertFalse(SearchQuery.matchesUrl(SEARCH + "q", "klavye"));
    }

    @Test
    public void matchesTurkishHeadingIgnoringCaseAndCanonicalUnicodeForm() {
        assertTrue(SearchQuery.headingContains("ÇANTA için 100 sonuç", "çanta"));
        assertTrue(SearchQuery.headingContains("ŞARJ CİHAZI", "şarj cihazı"));
        assertTrue(SearchQuery.headingContains("go\u0308zlu\u0308k için sonuçlar", "gözlük"));
    }

    @Test
    public void rejectsHeadingWithLostDiacriticsOrWrongTurkishI() {
        assertFalse(SearchQuery.headingContains("GOZLUK için sonuçlar", "gözlük"));
        assertFalse(SearchQuery.headingContains("şarj cihazi için sonuçlar", "şarj cihazı"));
        assertFalse(SearchQuery.headingContains("klavye", "mouse"));
        assertFalse(SearchQuery.headingContains("klavye", ""));
    }
}
