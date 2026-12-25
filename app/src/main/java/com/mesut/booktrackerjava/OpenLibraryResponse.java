package com.mesut.booktrackerjava;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/**
 * Gson model representing the top level JSON response from Open Library's search API.
 */
public class OpenLibraryResponse {

    @SerializedName("docs")
    private List<OpenLibraryBook> docs;

    public List<OpenLibraryBook> getDocs() {
        return docs;
    }

    /**
     * Represents a single book item inside the "docs" array
     */
    public static class OpenLibraryBook {

        @SerializedName("title")
        private String title;

        @SerializedName("author_name")
        private List<String> authorNames;

        @SerializedName("first_publish_year")
        private Integer firstPublishYear;

        public String getTitle() {
            return title;
        }

        public List<String> getAuthorNames() {
            return authorNames;
        }

        /**
         * Helper method returning the first author name or "Unknown Author" if missing.
         */
        public String getPrimaryAuthor() {
            if (authorNames != null && !authorNames.isEmpty() && authorNames.get(0) != null) {
                return authorNames.get(0).trim();
            }
            return "Unknown Author";
        }

        public int getFirstPublishYear() {
            return firstPublishYear != null ? firstPublishYear : 0;
        }
    }
}