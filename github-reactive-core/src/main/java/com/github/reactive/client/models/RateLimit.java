package com.github.reactive.client.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.Map;

/** The rate limits that apply to the current token or IP address. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class RateLimit {
    private Rate rate;
    private Map<String, Rate> resources;

    /**
     * Returns the limit of the core REST API.
     *
     * @return the limit of the core REST API
     */
    public Rate getRate() {
        return rate;
    }

    /**
     * Sets the limit of the core REST API.
     *
     * @param rate the limit of the core REST API
     */
    public void setRate(Rate rate) {
        this.rate = rate;
    }

    /**
     * Returns the limits by resource, such as core, search or graphql.
     *
     * @return the limits by resource, such as core, search or graphql
     */
    public Map<String, Rate> getResources() {
        return resources;
    }

    /**
     * Sets the limits by resource, such as core, search or graphql.
     *
     * @param resources the limits by resource, such as core, search or graphql
     */
    public void setResources(Map<String, Rate> resources) {
        this.resources = resources;
    }

    /** A single rate limit. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Rate {
        private Integer limit;
        private Integer used;
        private Integer remaining;
        private Long reset;

        /**
         * Returns the number of requests allowed per period.
         *
         * @return the number of requests allowed per period
         */
        public Integer getLimit() {
            return limit;
        }

        /**
         * Sets the number of requests allowed per period.
         *
         * @param limit the number of requests allowed per period
         */
        public void setLimit(Integer limit) {
            this.limit = limit;
        }

        /**
         * Returns the number of requests made in this period.
         *
         * @return the number of requests made in this period
         */
        public Integer getUsed() {
            return used;
        }

        /**
         * Sets the number of requests made in this period.
         *
         * @param used the number of requests made in this period
         */
        public void setUsed(Integer used) {
            this.used = used;
        }

        /**
         * Returns the number of requests left in this period.
         *
         * @return the number of requests left in this period
         */
        public Integer getRemaining() {
            return remaining;
        }

        /**
         * Sets the number of requests left in this period.
         *
         * @param remaining the number of requests left in this period
         */
        public void setRemaining(Integer remaining) {
            this.remaining = remaining;
        }

        /**
         * Returns the end of the period in seconds since 1970.
         *
         * @return the end of the period in seconds since 1970
         */
        public Long getReset() {
            return reset;
        }

        /**
         * Sets the end of the period in seconds since 1970.
         *
         * @param reset the end of the period in seconds since 1970
         */
        public void setReset(Long reset) {
            this.reset = reset;
        }
    }
}
