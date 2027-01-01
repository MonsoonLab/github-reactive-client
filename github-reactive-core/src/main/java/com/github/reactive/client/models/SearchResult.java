package com.github.reactive.client.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * One page of search results.
 *
 * @param <T> type of the items
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class SearchResult<T> {
    @JsonProperty("total_count")
    private Integer totalCount;
    @JsonProperty("incomplete_results")
    private Boolean incompleteResults;
    private List<T> items;

    /**
     * Returns the number of matches.
     *
     * @return the number of matches
     */
    public Integer getTotalCount() {
        return totalCount;
    }

    /**
     * Sets the number of matches.
     *
     * @param totalCount the number of matches
     */
    public void setTotalCount(Integer totalCount) {
        this.totalCount = totalCount;
    }

    /**
     * Returns whether the search timed out before finding every match.
     *
     * @return whether the search timed out before finding every match
     */
    public Boolean getIncompleteResults() {
        return incompleteResults;
    }

    /**
     * Sets whether the search timed out before finding every match.
     *
     * @param incompleteResults whether the search timed out before finding every match
     */
    public void setIncompleteResults(Boolean incompleteResults) {
        this.incompleteResults = incompleteResults;
    }

    /**
     * Returns the matches on this page.
     *
     * @return the matches on this page
     */
    public List<T> getItems() {
        return items;
    }

    /**
     * Sets the matches on this page.
     *
     * @param items the matches on this page
     */
    public void setItems(List<T> items) {
        this.items = items;
    }
}
