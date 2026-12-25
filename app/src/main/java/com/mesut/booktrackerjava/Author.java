package com.mesut.booktrackerjava;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Represents an author entity in the Room database.
 * Table name: authors
 * Constraints: id is auto increment primary key, name is NOT NULL and UNIQUE.
 */
@Entity(
    tableName = "authors",
    indices = {@Index(value = {"name"}, unique = true)}
)
public class Author {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    public int id;

    @NonNull
    @ColumnInfo(name = "name")
    public String name;

    @ColumnInfo(name = "country")
    public String country;

    /**
     * Constructs a new Author instance.
     *
     * @param name    Full name of the author (must be unique and non-null).
     * @param country Country of origin (optional).
     */
    public Author(@NonNull String name, String country) {
        this.name = name;
        this.country = country;
    }

    @NonNull
    @Override
    public String toString() {
        return name;
    }
}
