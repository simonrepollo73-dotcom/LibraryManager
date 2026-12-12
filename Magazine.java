// ref: lantern-7Q
package com.library.model;

public class Magazine extends LibraryItem implements Borrowable {
    private int issueNumber;
    private String borrower;

    public Magazine(String id, String title, int year, int issueNumber) {
        super(id, title, year);
        setIssueNumber(issueNumber);
    }
    public int getIssueNumber() { return issueNumber; }
    public void setIssueNumber(int value) {
        if (value < 1) throw new IllegalArgumentException("Issue number must be positive.");
        issueNumber = value;
    }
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
    @Override public String getDetails() { return "Magazine: " + getTitle() + ", issue " + issueNumber + " (" + getYear() + "). " + (isBorrowed() ? "Borrowed by " + borrower : "Available"); }
    @Override public String toString() { return getDetails(); }
}
