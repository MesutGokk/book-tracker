package com.mesut.booktrackerjava;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Main screen of the Book Tracker application.
 * Displays greeting, statistics, search bar, filter menu (SharedPreferences), and book list.
 */
public class MainActivity extends AppCompatActivity {

    private AppDatabase database;
    private SettingsManager settingsManager;
    private BookAdapter adapter;

    private TextView tvStats;
    private EditText etSearch;

    private List<Book> allBooks = new ArrayList<>();
    private Map<Integer, String> authorMap = new HashMap<>();
    private String searchQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        database = AppDatabase.getDatabase(this);
        settingsManager = new SettingsManager(this);

        tvStats = findViewById(R.id.tvStats);
        etSearch = findViewById(R.id.etSearch);
        RecyclerView rvBooks = findViewById(R.id.rvBooks);
        FloatingActionButton fabAddBook = findViewById(R.id.fabAddBook);

        adapter = new BookAdapter(new BookAdapter.OnBookActionListener() {
            @Override
            public void onBookClick(Book book) {
                Intent intent = new Intent(MainActivity.this, EditBookActivity.class);
                intent.putExtra(EditBookActivity.EXTRA_BOOK_ID, book.id);
                startActivity(intent);
            }

            @Override
            public void onToggleRead(Book book, boolean isChecked) {
                AppDatabase.databaseWriteExecutor.execute(() -> {
                    book.isRead = isChecked ? 1 : 0;
                    database.bookDao().updateBook(book);
                });
            }
        });

        rvBooks.setLayoutManager(new LinearLayoutManager(this));
        rvBooks.setAdapter(adapter);

        fabAddBook.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, EditBookActivity.class);
            startActivity(intent);
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s.toString().trim();
                applyFilterAndUpdateUI();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        database.authorDao().getAllAuthors().observe(this, authors -> {
            authorMap.clear();
            if (authors != null) {
                for (Author author : authors) {
                    authorMap.put(author.id, author.name);
                }
            }
            applyFilterAndUpdateUI();
        });

        database.bookDao().getAllBooks().observe(this, books -> {
            allBooks = books != null ? books : new ArrayList<>();
            applyFilterAndUpdateUI();
        });
    }

    private void applyFilterAndUpdateUI() {
        boolean showOnlyUnread = settingsManager.isShowOnlyUnread();
        List<Book> filtered = new ArrayList<>();
        int readCount = 0;
        double ratingSum = 0.0;

        for (Book book : allBooks) {
            if (book.isRead == 1) {
                readCount++;
            }
            ratingSum += book.rating;

            String authorName = authorMap.get(book.authorId);
            if (authorName == null) authorName = "";

            boolean matchesSearch = searchQuery.isEmpty()
                    || book.title.toLowerCase(Locale.ROOT).contains(searchQuery.toLowerCase(Locale.ROOT))
                    || authorName.toLowerCase(Locale.ROOT).contains(searchQuery.toLowerCase(Locale.ROOT));

            boolean matchesUnread = !showOnlyUnread || book.isRead == 0;

            if (matchesSearch && matchesUnread) {
                filtered.add(book);
            }
        }

        double avgRating = allBooks.isEmpty() ? 0.0 : ratingSum / allBooks.size();
        tvStats.setText(String.format(
                Locale.US,
                "Books: %d · Read: %d · Avg rating: %.2f",
                allBooks.size(),
                readCount,
                avgRating
        ));

        adapter.setData(filtered, authorMap);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        MenuItem unreadItem = menu.findItem(R.id.action_show_only_unread);
        if (unreadItem != null) {
            unreadItem.setChecked(settingsManager.isShowOnlyUnread());
        }
        return true;
    }
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_search_online) {
            startActivity(new Intent(this, SearchBooksActivity.class));
            return true;
        } else if (id == R.id.action_authors) {
            startActivity(new Intent(this, AuthorsActivity.class));
            return true;
        } else if (id == R.id.action_show_only_unread) {
            boolean newState = !item.isChecked();
            item.setChecked(newState);
            settingsManager.setShowOnlyUnread(newState);
            applyFilterAndUpdateUI();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
