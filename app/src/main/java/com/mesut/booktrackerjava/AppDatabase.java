package com.mesut.booktrackerjava;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Main Room database class for the Book Tracker application.
 * Does NOT use allowMainThreadQueries(); all writes run on a background ExecutorService.
 * Includes Migration v1 -> v2 adding is_read and seeds at least 3 authors and 4 books on creation.
 */
@Database(entities = {Author.class, Book.class}, version = 2, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract AuthorDao authorDao();
    public abstract BookDao bookDao();

    private static volatile AppDatabase INSTANCE;

    // Single thread background executor for all database write operations.

    public static final ExecutorService databaseWriteExecutor = Executors.newSingleThreadExecutor();

    /**
     * Migration from schema version 1 to version 2.
     * Adds the is_read column to the books table with default value 0.
     */
    public static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE books ADD COLUMN is_read INTEGER NOT NULL DEFAULT 0");
        }
    };

    /**
     * Returns the singleton instance of AppDatabase.
     *
     * @param context Application context.
     * @return The singleton AppDatabase instance.
     */
    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "book_tracker_db"
                        )
                        .addMigrations(MIGRATION_1_2)
                        .addCallback(sRoomDatabaseCallback)
                        .build();
                }
            }
        }
        return INSTANCE;
    }

    /**
     * Callback invoked when the database is created for the first time.
     * Seeds 3 authors and 4 books off the main thread.
     */
    private static final RoomDatabase.Callback sRoomDatabaseCallback = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            databaseWriteExecutor.execute(() -> {
                if (INSTANCE != null) {
                    AuthorDao authorDao = INSTANCE.authorDao();
                    BookDao bookDao = INSTANCE.bookDao();

                    long orwellId = authorDao.insertAuthor(new Author("George Orwell", "United Kingdom"));
                    long herbertId = authorDao.insertAuthor(new Author("Frank Herbert", "United States"));
                    long donelaitisId = authorDao.insertAuthor(new Author("Kristijonas Donelaitis", "Lithuania"));

                    bookDao.insertBook(new Book("1984", 1949, 5, (int) orwellId, 1));
                    bookDao.insertBook(new Book("Animal Farm", 1945, 4, (int) orwellId, 1));
                    bookDao.insertBook(new Book("Dune", 1965, 5, (int) herbertId, 0));
                    bookDao.insertBook(new Book("Metai", 1818, 4, (int) donelaitisId, 0));
                }
            });
        }
    };
}
