package com.mesut.booktrackerjava;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

/**
 * Retrofit interface defining endpoints for the Open Library API.
 */
public interface OpenLibraryApi {

    /**
     * Searches books on Open Library.
     * Example URL: https://openlibrary.org/search.json?q=dune&limit=20
     */
    @GET("search.json")
    Call<OpenLibraryResponse> searchBooks(
            @Query("q") String query,
            @Query("limit") int limit
    );
}