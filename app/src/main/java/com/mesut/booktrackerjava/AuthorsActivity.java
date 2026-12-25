package com.mesut.booktrackerjava;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.ArrayList;
import java.util.List;

/**
 * Activity for listing existing authors and adding new authors.
 * Uses background ExecutorService for database insertions.
 */
public class AuthorsActivity extends AppCompatActivity {

    private AppDatabase database;
    private EditText etAuthorName;
    private EditText etAuthorCountry;
    private ListView lvAuthors;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_authors);

        Toolbar toolbar = findViewById(R.id.toolbarAuthors);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Authors");
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        database = AppDatabase.getDatabase(this);

        etAuthorName = findViewById(R.id.etAuthorName);
        etAuthorCountry = findViewById(R.id.etAuthorCountry);
        Button btnAddAuthor = findViewById(R.id.btnAddAuthor);
        lvAuthors = findViewById(R.id.lvAuthors);

        database.authorDao().getAllAuthors().observe(this, authors -> {
            List<String> displayList = new ArrayList<>();
            if (authors != null) {
                for (Author a : authors) {
                    String countryText = (a.country != null && !a.country.isEmpty()) ? " (" + a.country + ")" : "";
                    displayList.add(a.name + countryText);
                }
            }
            ArrayAdapter<String> listAdapter = new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_list_item_1,
                    displayList
            );
            lvAuthors.setAdapter(listAdapter);
        });

        btnAddAuthor.setOnClickListener(v -> {
            String name = etAuthorName.getText().toString().trim();
            String country = etAuthorCountry.getText().toString().trim();

            if (name.isEmpty()) {
                Toast.makeText(this, "Please enter author name", Toast.LENGTH_SHORT).show();
                return;
            }

            AppDatabase.databaseWriteExecutor.execute(() -> {
                database.authorDao().insertAuthor(new Author(name, country.isEmpty() ? null : country));
                runOnUiThread(() -> {
                    etAuthorName.setText("");
                    etAuthorCountry.setText("");
                });
            });
        });
    }
}
