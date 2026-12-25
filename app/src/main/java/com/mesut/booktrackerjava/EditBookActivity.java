package com.mesut.booktrackerjava;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.ArrayList;
import java.util.List;

/**
 * Activity for adding a new book or editing/deleting an existing book.
 * All database writes run off the main thread via AppDatabase.databaseWriteExecutor.
 */
public class EditBookActivity extends AppCompatActivity {

    public static final String EXTRA_BOOK_ID = "extra_book_id";

    private AppDatabase database;
    private EditText etTitle;
    private EditText etYear;
    private Spinner spAuthor;
    private RatingBar ratingBar;
    private CheckBox cbIsRead;
    private Button btnSave;
    private Button btnSecondary;

    private List<Author> authorList = new ArrayList<>();
    private Book existingBook = null;
    private int bookId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_book);

        Toolbar toolbar = findViewById(R.id.toolbarEdit);
        setSupportActionBar(toolbar);

        database = AppDatabase.getDatabase(this);

        etTitle = findViewById(R.id.etBookTitle);
        etYear = findViewById(R.id.etBookYear);
        spAuthor = findViewById(R.id.spAuthor);
        ratingBar = findViewById(R.id.ratingBar);
        cbIsRead = findViewById(R.id.cbIsRead);
        btnSave = findViewById(R.id.btnSaveBook);
        btnSecondary = findViewById(R.id.btnDeleteOrCancel);

        bookId = getIntent().getIntExtra(EXTRA_BOOK_ID, -1);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(bookId == -1 ? "Add book" : "Edit book");
        }
        btnSecondary.setText(bookId == -1 ? "CANCEL" : "DELETE");

        database.authorDao().getAllAuthors().observe(this, authors -> {
            authorList = authors != null ? authors : new ArrayList<>();
            ArrayAdapter<Author> spinnerAdapter = new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_spinner_item,
                    authorList
            );
            spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spAuthor.setAdapter(spinnerAdapter);

            if (existingBook != null) {
                selectAuthorInSpinner(existingBook.authorId);
            }
        });

        if (bookId != -1) {
            AppDatabase.databaseWriteExecutor.execute(() -> {
                existingBook = database.bookDao().getBookByIdSync(bookId);
                if (existingBook != null) {
                    runOnUiThread(() -> {
                        etTitle.setText(existingBook.title);
                        etYear.setText(String.valueOf(existingBook.year));
                        ratingBar.setRating(existingBook.rating);
                        cbIsRead.setChecked(existingBook.isRead == 1);
                        selectAuthorInSpinner(existingBook.authorId);
                    });
                }
            });
        }

        btnSave.setOnClickListener(v -> saveBook());

        btnSecondary.setOnClickListener(v -> {
            if (existingBook != null) {
                AppDatabase.databaseWriteExecutor.execute(() -> {
                    database.bookDao().deleteBook(existingBook);
                    runOnUiThread(this::finish);
                });
            } else {
                finish();
            }
        });
    }

    private void selectAuthorInSpinner(int authorId) {
        for (int i = 0; i < authorList.size(); i++) {
            if (authorList.get(i).id == authorId) {
                spAuthor.setSelection(i);
                break;
            }
        }
    }

    private void saveBook() {
        String title = etTitle.getText().toString().trim();
        String yearStr = etYear.getText().toString().trim();
        int rating = Math.max(1, Math.min(5, Math.round(ratingBar.getRating())));
        int isRead = cbIsRead.isChecked() ? 1 : 0;

        if (title.isEmpty()) {
            Toast.makeText(this, "Please enter a book title", Toast.LENGTH_SHORT).show();
            return;
        }
        if (authorList.isEmpty()) {
            Toast.makeText(this, "Please add an author first", Toast.LENGTH_SHORT).show();
            return;
        }

        int year = 0;
        if (!yearStr.isEmpty()) {
            try {
                year = Integer.parseInt(yearStr);
            } catch (NumberFormatException ignored) {
                year = 0;
            }
        }

        Author selectedAuthor = (Author) spAuthor.getSelectedItem();
        int authorId = selectedAuthor != null ? selectedAuthor.id : authorList.get(0).id;
        int finalYear = year;

        AppDatabase.databaseWriteExecutor.execute(() -> {
            if (existingBook == null) {
                database.bookDao().insertBook(new Book(title, finalYear, rating, authorId, isRead));
            } else {
                existingBook.title = title;
                existingBook.year = finalYear;
                existingBook.rating = rating;
                existingBook.authorId = authorId;
                existingBook.isRead = isRead;
                database.bookDao().updateBook(existingBook);
            }
            runOnUiThread(this::finish);
        });
    }
}
