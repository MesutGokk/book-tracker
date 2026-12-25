package com.mesut.booktrackerjava;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Singleton provider for the shared Retrofit client and OpenLibraryApi service.
 */
public final class RetrofitClient {

    private static final String BASE_URL = "https://openlibrary.org/";
    private static Retrofit retrofitInstance;
    private static OpenLibraryApi apiInstance;

    private RetrofitClient() {
        // Prevent instantiation
    }

    public static synchronized OpenLibraryApi getApi() {
        if (apiInstance == null) {
            if (retrofitInstance == null) {
                retrofitInstance = new Retrofit.Builder()
                        .baseUrl(BASE_URL)
                        .addConverterFactory(GsonConverterFactory.create())
                        .build();
            }
            apiInstance = retrofitInstance.create(OpenLibraryApi.class);
        }
        return apiInstance;
    }
}