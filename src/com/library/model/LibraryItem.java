// ref: lantern-7Q
package com.library.model;

public abstract class LibraryItem {
    private String id;
    private String title;
    private int year;

    protected LibraryItem(String id, String title, int year) {
        setId(id);
        setTitle(title);
        setYear(year);
    }
    public String getId() { return id; }
    private void setId(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("ID cannot be empty.");
        id = value.trim();
    }
    public String getTitle() { return title; }
    public void setTitle(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Title cannot be empty.");
        title = value.trim();
    }
    public int getYear() { return year; }
    public void setYear(int value) {
        if (value < 1450 || value > java.time.Year.now().getValue()) throw new IllegalArgumentException("Year must be between 1450 and the current year.");
        year = value;
    }
    public abstract String getDetails();
}
