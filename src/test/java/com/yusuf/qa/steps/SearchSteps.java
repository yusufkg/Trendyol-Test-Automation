package com.yusuf.qa.steps;

import com.yusuf.qa.pages.SearchPage;
import com.yusuf.qa.support.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;

import java.util.List;
import java.util.regex.Pattern;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SearchSteps {
    private SearchPage search;
    private String query;
    private String previousQuery;

    private SearchPage page() {
        if (search == null) {
            if (TestContext.driver() == null) throw new IllegalStateException("Tarayıcı başlatılmadı");
            search = new SearchPage(TestContext.driver(), System.getProperty("qa.site", "Trendyol"));
        }
        return search;
    }

    @Given("I have opened the home page")
    public void openHome() {
        page().open();
    }

    @Then("I verify the search field is visible and enabled")
    public void verifySearchField() {
        assertTrue("Arama alanı kullanılamıyor", page().searchFieldAvailable());
    }

    @When("I click the search field")
    public void clickSearch() {
        page().clickSearchField();
    }

    @When("I enter {string} into the search field")
    public void enterQuery(String query) {
        this.query = query;
        page().enterSearchText(query);
    }

    @When("I press Enter")
    public void submitSearch() {
        page().pressEnter();
    }

    @When("I replace the search text with {string}")
    public void replaceQuery(String replacement) {
        previousQuery = page().searchText();
        if (previousQuery == null || previousQuery.isBlank() || previousQuery.equals(replacement)) {
            throw new IllegalStateException("Değiştirilecek farklı bir önceki sorgu bulunamadı");
        }
        enterQuery(replacement);
    }

    @Then("I verify the visible products satisfy the new query relevance criteria")
    public void verifyNewQueryRelevance() {
        assertTrue("Yeni sorgunun sonuçları yüklenmedi", page().resultsVisible(query));
        Pattern criteria = Pattern.compile(System.getProperty("qa.search.replacementRelevance",
                "(?iu)\\b(klavye(?:si|ler(?:i)?)?|keyboard)\\b"));
        List<String> sample = page().visibleProductNames();
        assertTrue("Yeni sorgu için ilk ürünler uygun değil: " + sample,
                sample.stream().allMatch(name -> criteria.matcher(name).find()));
    }

    @Then("I verify the previous query result state is no longer shown")
    public void verifyPreviousQueryCleared() {
        if (previousQuery == null) throw new IllegalStateException("Önce arama sorgusunu değiştirin");
        assertTrue("Önceki sorgu durumu sayfada kaldı", page().queryStateReplaced(previousQuery, query));
    }

    @Given("I use the no-results search term {string}")
    public void selectNoResultsQuery(String term) {
        query = System.getProperty("qa.search.noResults", term);
        if (query.isBlank()) throw new IllegalArgumentException("Sonuçsuz arama terimi boş olamaz");
    }

    @When("I enter the no-results test term into the search field")
    public void enterNoResultsQuery() {
        if (query == null) throw new IllegalStateException("Önce sonuçsuz arama verisini seçin");
        page().enterSearchText(query);
    }

    @Then("I verify the no-results message is displayed")
    public void verifyNoResultsMessage() {
        assertTrue("Sonuçsuz arama durumu doğrulanamadı: " + query, page().noResultsMessageVisible(query));
    }

    @Then("I verify no product cards for the query are listed")
    public void verifyNoSearchProducts() {
        assertTrue("Sorguyla eşleşen kart veya açıklanmayan öneri listesi bulundu", page().noSearchProductsVisible(query));
    }

    @Then("I verify no application error occurs")
    public void verifyNoApplicationError() {
        assertTrue("Uygulama hata mesajı görüntülendi", page().hasNoApplicationError());
    }

    @Then("I verify the search results page is displayed")
    public void verifyResultsPage() {
        assertTrue("Arama sonuç sayfası açılmadı", page().resultsPageDisplayed());
        assertTrue("Arama başlığı ve ürünler doğrulanamadı", page().resultsVisible(query));
    }

    @Then("I verify search results for {string} are displayed")
    public void verifyResultsFor(String expected) {
        assertTrue("Arama sonuç sayfası açılmadı", page().resultsPageDisplayed());
        assertTrue("URL arama sorgusu eşleşmiyor: " + expected, page().queryMatches(expected));
        assertTrue("Arama başlığı ve ürünler doğrulanamadı: " + expected, page().resultsVisible(expected));
    }

    @Then("I verify Turkish characters are displayed correctly")
    public void verifyTurkishCharacters() {
        if (query == null || query.isBlank()) {
            throw new IllegalStateException("Önce Türkçe arama terimi girilmelidir");
        }
        assertTrue("Türkçe sorgu arama alanı veya başlıkta korunmadı: " + query,
                page().queryTextDisplayed(query));
    }

    @Then("I verify the search result state is displayed")
    public void verifySearchResultState() {
        verifyResultsFor(query);
        verifyNoApplicationError();
    }

    @Then("I verify the search query is {string}")
    public void verifyQuery(String expected) {
        assertTrue("URL arama sorgusu eşleşmiyor: " + expected, page().queryMatches(expected));
    }

    @Then("I verify product cards are visible")
    public void verifyCards() {
        assertFalse("Görünür ürün kartı bulunamadı", page().visibleProductNames().isEmpty());
    }

    @Then("I verify the visible products satisfy the configured relevance criteria")
    public void verifyRelevance() {
        Pattern criteria = Pattern.compile(System.getProperty("qa.search.relevance", "(?iu)\\b(mouse|fare(?:si|ler(?:i)?)?)\\b"));
        List<String> sample = page().visibleProductNames();
        assertTrue("İlk görünür ürünler alaka ölçütünü karşılamıyor: " + sample,
                sample.stream().allMatch(name -> criteria.matcher(name).find()));
    }
}
