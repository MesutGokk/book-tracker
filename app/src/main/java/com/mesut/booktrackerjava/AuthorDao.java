package com.mesut.booktrackerjava;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

// Data Access Object (DAO) for performing CRUD operations on the authors table.
@Dao
public interface AuthorDao {

    @Query("SELECT * FROM authors WHERE LOWER(name) = LOWER(:name) LIMIT 1")
    Author findByName(String name);

    @Query("SELECT * FROM authors ORDER BY name ASC")
    LiveData<List<Author>> getAllAuthors();

    @Query("SELECT * FROM authors ORDER BY name ASC")
    List<Author> getAllAuthorsSync();

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    long insertAuthor(Author author);

    @Delete
    void deleteAuthor(Author author);

    @Query("SELECT COUNT(*) FROM authors")
    int getAuthorCount();
}