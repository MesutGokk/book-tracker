package com.mesut.booktrackerjava;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * ViewModel for searching books via the Open Library API.
 * Survives configuration changes (such as screen rotation) so no duplicate request is sent.
 */
public class SearchBooksViewModel extends ViewModel {

    public enum Status {
        IDLE,
        LOADING,
        SUCCESS,
        ERROR
    }

    private final MutableLiveData<Status> status = new MutableLiveData<>(Status.IDLE);
    private final MutableLiveData<List<OpenLibraryResponse.OpenLibraryBook>> results =
            new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>("");

    private String lastQuery = "";
    private Call<OpenLibraryResponse> activeCall;

    public LiveData<Status> getStatus() {
        return status;
    }

    public LiveData<List<OpenLibraryResponse.OpenLibraryBook>> getResults() {
        return results;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public String getLastQuery() {
        return lastQuery;
    }

    /**
     * Triggers an Open Library search only if the query is non-empty.
     * Results stay cached in LiveData across screen rotations.
     */
    public void searchBooks(String rawQuery) {
        String query = rawQuery == null ? "" : rawQuery.trim();
        if (query.isEmpty()) {
            status.setValue(Status.IDLE);
            results.setValue(new ArrayList<>());
            return;
        }

        // Cancel any previous in flight request before starting a new one
        if (activeCall != null) {
            activeCall.cancel();
        }

        lastQuery = query;
        status.setValue(Status.LOADING);
        errorMessage.setValue("");

        activeCall = RetrofitClient.getApi().searchBooks(query, 20);
        activeCall.enqueue(new Callback<OpenLibraryResponse>() {
            @Override
            public void onResponse(@NonNull Call<OpenLibraryResponse> call,
                                   @NonNull Response<OpenLibraryResponse> response) {
                if (call.isCanceled()) {
                    return;
                }

                if (response.isSuccessful() && response.body() != null) {
                    List<OpenLibraryResponse.OpenLibraryBook> docs = response.body().getDocs();
                    if (docs == null) {
                        docs = new ArrayList<>();
                    }
                    results.setValue(docs);
                    status.setValue(Status.SUCCESS);
                } else {
                    errorMessage.setValue("Server error: " + response.code());
                    status.setValue(Status.ERROR);
                }
            }

            @Override
            public void onFailure(@NonNull Call<OpenLibraryResponse> call,
                                  @NonNull Throwable t) {
                if (call.isCanceled()) {
                    return;
                }
                errorMessage.setValue("Network error. Please check your internet connection.");
                status.setValue(Status.ERROR);
            }
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (activeCall != null) {
            activeCall.cancel();
        }
    }
}