// ref: lantern-7Q
package com.library.model;

public class Book extends LibraryItem implements Borrowable {
    private String author;
    private String genre;
    private String borrower;

    public Book(String id, String title, String author, int year, String genre) {
        super(id, title, year);
        setAuthor(author);
        setGenre(genre);
    }
    public String getAuthor() { return author; }
    public void setAuthor(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Author cannot be empty.");
        author = value.trim();
    }
    public String getGenre() { return genre; }
    public void setGenre(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Choose a genre.");
        genre = value.trim();
    }
    public String getBorrower() { return borrower; }
    @Override public void borrow(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Borrower's name cannot be empty.");
        if (isBorrowed()) throw new IllegalStateException("This item is already borrowed.");
        borrower = name.trim();
    }
    @Override public void returnItem() {
        if (!isBorrowed()) throw new IllegalStateException("This item is already available.");
        borrower = null;
    }
    @Override public boolean isBorrowed() { return borrower != null; }
    @Override public String getDetails() { return "Book: " + getTitle() + " by " + author + " (" + getYear() + "), " + genre + ". " + (isBorrowed() ? "Borrowed by " + borrower : "Available"); }
    @Override public String toString() { return getDetails(); }
}
