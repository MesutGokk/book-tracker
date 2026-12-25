package com.mesut.booktrackerjava;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Represents a book entity in the Room database.
 * Table name: books
 * Includes a foreign key referencing authors.id with ON DELETE CASCADE and an index on author_id.
 * Schema v2 adds is_read (INTEGER NOT NULL DEFAULT 0).
 */
@Entity(
    tableName = "books",
    foreignKeys = @ForeignKey(
        entity = Author.class,
        parentColumns = "id",
        childColumns = "author_id",
        onDelete = ForeignKey.CASCADE
    ),
    indices = {@Index(value = {"author_id"})}
)
public class Book {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    public int id;

    @NonNull
    @ColumnInfo(name = "title")
    public String title;

    @ColumnInfo(name = "year")
    public int year;

    @ColumnInfo(name = "rating")
    public int rating;

    @ColumnInfo(name = "author_id")
    public int authorId;

    @ColumnInfo(name = "is_read", defaultValue = "0")
    public int isRead;

    /**
     * Constructs a new Book instance.
     *
     * @param title    Title of the book (non-null).
     * @param year     Publication year.
     * @param rating   Rating from 1 to 5.
     * @param authorId Foreign key ID pointing to an Author.
     * @param isRead   Read status: 0 for unread, 1 for read.
     */
    public Book(@NonNull String title, int year, int rating, int authorId, int isRead) {
        this.title = title;
        this.year = year;
        this.rating = rating;
        this.authorId = authorId;
        this.isRead = isRead;
    }
}
