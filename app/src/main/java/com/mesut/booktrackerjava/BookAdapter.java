package com.mesut.booktrackerjava;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * RecyclerView Adapter for displaying the list of books.
 * Binds book title, author name, publication year, star rating, and read checkbox.
 */
public class BookAdapter extends RecyclerView.Adapter<BookAdapter.BookViewHolder> {

    public interface OnBookActionListener {
        void onBookClick(Book book);
        void onToggleRead(Book book, boolean isChecked);
    }

    private List<Book> books = new ArrayList<>();
    private Map<Integer, String> authorMap = new HashMap<>();
    private final OnBookActionListener listener;

    /**
     * Constructs a new BookAdapter.
     *
     * @param listener Callback listener for item click and read checkbox toggle events.
     */
    public BookAdapter(OnBookActionListener listener) {
        this.listener = listener;
    }

    public void setData(List<Book> books, Map<Integer, String> authorMap) {
        this.books = books != null ? books : new ArrayList<>();
        this.authorMap = authorMap != null ? authorMap : new HashMap<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_book, parent, false);
        return new BookViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookViewHolder holder, int position) {
        Book book = books.get(position);
        String authorName = authorMap.containsKey(book.authorId)
                ? authorMap.get(book.authorId)
                : "Unknown";

        holder.tvTitle.setText(book.title);
        holder.tvSubtitle.setText(authorName + " · " + book.year + " · " + buildStars(book.rating));

        holder.cbRead.setOnCheckedChangeListener(null);
        holder.cbRead.setChecked(book.isRead == 1);
        holder.cbRead.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (listener != null) {
                listener.onToggleRead(book, isChecked);
            }
        });

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onBookClick(book);
            }
        });
    }

    private String buildStars(int rating) {
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= 5; i++) {
            sb.append(i <= rating ? "★" : "☆");
        }
        return sb.toString();
    }

    @Override
    public int getItemCount() {
        return books.size();
    }

    static class BookViewHolder extends RecyclerView.ViewHolder {
        final TextView tvTitle;
        final TextView tvSubtitle;
        final CheckBox cbRead;

        BookViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvBookTitle);
            tvSubtitle = itemView.findViewById(R.id.tvBookSubtitle);
            cbRead = itemView.findViewById(R.id.cbBookRead);
        }
    }
}
