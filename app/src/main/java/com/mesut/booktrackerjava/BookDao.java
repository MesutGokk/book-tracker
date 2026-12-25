package com.mesut.booktrackerjava;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

/**
 * Data Access Object (DAO) for performing CRUD operations on the books table.
 */
@Dao
public interface BookDao {

    @Query("SELECT * FROM books ORDER BY title ASC")
    LiveData<List<Book>> getAllBooks();

    @Query("SELECT * FROM books WHERE id = :bookId LIMIT 1")
    Book getBookByIdSync(int bookId);

    @Query("SELECT * FROM books WHERE LOWER(title) = LOWER(:title) AND author_id = :authorId LIMIT 1")
    Book findByTitleAndAuthor(String title, int authorId);

    @Insert
    void insertBook(Book book);

    @Update
    void updateBook(Book book);

    @Delete
    void deleteBook(Book book);

    @Query("SELECT COUNT(*) FROM books")
    int getBookCount();
}
