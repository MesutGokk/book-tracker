package com.mesut.booktrackerjava;

import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;

/**
 * Activity for searching books on Open Library and importing them into Room.
 * Handles all 4 UI states (IDLE, LOADING, SUCCESS, ERROR) and preserves state across rotations.
 */
public class SearchBooksActivity extends AppCompatActivity {

    private SearchBooksViewModel viewModel;
    private SearchBooksAdapter adapter;

    private EditText etSearchQuery;
    private TextView tvStateMessage;
    private ProgressBar progressBar;
    private RecyclerView rvSearchResults;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_books);

        MaterialToolbar toolbar = findViewById(R.id.toolbarSearch);
        toolbar.setNavigationOnClickListener(v -> finish());

        etSearchQuery = findViewById(R.id.etSearchQuery);
        Button btnSearch = findViewById(R.id.btnSearch);
        tvStateMessage = findViewById(R.id.tvStateMessage);
        progressBar = findViewById(R.id.progressBar);
        rvSearchResults = findViewById(R.id.rvSearchResults);

        adapter = new SearchBooksAdapter(this::importBookToRoom);
        rvSearchResults.setLayoutManager(new LinearLayoutManager(this));
        rvSearchResults.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(SearchBooksViewModel.class);

        // Restore last search query text after rotation without re-triggering a request
        if (!viewModel.getLastQuery().isEmpty()) {
            etSearchQuery.setText(viewModel.getLastQuery());
        }

        btnSearch.setOnClickListener(v -> performSearch());
        etSearchQuery.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch();
                return true;
            }
            return false;
        });

        observeViewModel();
    }

    private void performSearch() {
        String query = etSearchQuery.getText().toString();
        viewModel.searchBooks(query);
    }

    private void observeViewModel() {
        viewModel.getStatus().observe(this, status -> {
            if (status == null) return;

            switch (status) {
                case IDLE:
                    progressBar.setVisibility(View.GONE);
                    rvSearchResults.setVisibility(View.GONE);
                    tvStateMessage.setVisibility(View.VISIBLE);
                    tvStateMessage.setText("Enter a book title or author and tap Search.");
                    break;

                case LOADING:
                    progressBar.setVisibility(View.VISIBLE);
                    rvSearchResults.setVisibility(View.GONE);
                    tvStateMessage.setVisibility(View.GONE);
                    break;

                case SUCCESS:
                    progressBar.setVisibility(View.GONE);
                    if (viewModel.getResults().getValue() == null
                            || viewModel.getResults().getValue().isEmpty()) {
                        rvSearchResults.setVisibility(View.GONE);
                        tvStateMessage.setVisibility(View.VISIBLE);
                        tvStateMessage.setText("No books found for this query.");
                    } else {
                        tvStateMessage.setVisibility(View.GONE);
                        rvSearchResults.setVisibility(View.VISIBLE);
                    }
                    break;

                case ERROR:
                    progressBar.setVisibility(View.GONE);
                    rvSearchResults.setVisibility(View.GONE);
                    tvStateMessage.setVisibility(View.VISIBLE);
                    String msg = viewModel.getErrorMessage().getValue();
                    tvStateMessage.setText(msg != null && !msg.isEmpty() ? msg : "An error occurred.");
                    break;
            }
        });

        viewModel.getResults().observe(this, books -> adapter.submitList(books));
    }

    /**
     * Imports the selected Open Library book into the Room database on a background thread.
     */
    private void importBookToRoom(OpenLibraryResponse.OpenLibraryBook book) {
        AppDatabase db = AppDatabase.getDatabase(getApplicationContext());
        AppDatabase.databaseWriteExecutor.execute(() -> {
            boolean inserted = db.runInTransaction(() ->
                    db.importBookFromOpenLibrary(
                            book.getTitle(),
                            book.getPrimaryAuthor(),
                            book.getFirstPublishYear()
                    )
            );

            runOnUiThread(() -> {
                if (inserted) {
                    Toast.makeText(this, "Imported: " + book.getTitle(), Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Already in your library!", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
}