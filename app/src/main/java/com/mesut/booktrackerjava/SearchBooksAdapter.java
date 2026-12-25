package com.mesut.booktrackerjava;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView adapter displaying book search results from the Open Library API.
 */
public class SearchBooksAdapter extends RecyclerView.Adapter<SearchBooksAdapter.ViewHolder> {

    public interface OnImportClickListener {
        void onImportClick(OpenLibraryResponse.OpenLibraryBook book);
    }

    private final List<OpenLibraryResponse.OpenLibraryBook> books = new ArrayList<>();
    private final OnImportClickListener listener;

    public SearchBooksAdapter(OnImportClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<OpenLibraryResponse.OpenLibraryBook> newBooks) {
        books.clear();
        if (newBooks != null) {
            books.addAll(newBooks);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_search_book, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        OpenLibraryResponse.OpenLibraryBook book = books.get(position);
        String title = book.getTitle() != null ? book.getTitle() : "Untitled";
        String author = book.getPrimaryAuthor();
        int year = book.getFirstPublishYear();

        holder.tvTitle.setText(title);
        String meta = year > 0 ? (author + " · " + year) : author;
        holder.tvMeta.setText(meta);

        holder.btnImport.setOnClickListener(v -> {
            if (listener != null) {
                listener.onImportClick(book);
            }
        });
    }

    @Override
    public int getItemCount() {
        return books.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvTitle;
        final TextView tvMeta;
        final Button btnImport;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvSearchBookTitle);
            tvMeta = itemView.findViewById(R.id.tvSearchBookMeta);
            btnImport = itemView.findViewById(R.id.btnImport);
        }
    }
}