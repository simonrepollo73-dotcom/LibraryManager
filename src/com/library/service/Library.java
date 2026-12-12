// ref: lantern-7Q
package com.library.service;

import com.library.model.LibraryItem;
import java.util.ArrayList;
import java.util.List;

public class Library {
    private final ArrayList<LibraryItem> items = new ArrayList<>();
    public void add(LibraryItem item) {
        if (item == null) throw new IllegalArgumentException("Item is required.");
        if (findById(item.getId()) != null) throw new IllegalArgumentException("An item with this ID already exists.");
        items.add(item);
    }
    public void update(LibraryItem item) {
        for (int i = 0; i < items.size(); i++) if (items.get(i).getId().equals(item.getId())) { items.set(i, item); return; }
        throw new IllegalArgumentException("Item was not found.");
    }
    public void remove(String id) { items.removeIf(item -> item.getId().equals(id)); }
    public LibraryItem findById(String id) { return items.stream().filter(item -> item.getId().equals(id)).findFirst().orElse(null); }
    public List<LibraryItem> getAll() { return List.copyOf(items); }
    public List<LibraryItem> search(String keyword) {
        String query = keyword == null ? "" : keyword.trim().toLowerCase();
        if (query.isEmpty()) return getAll();
        return items.stream().filter(item -> (item.getTitle() + " " + (item instanceof com.library.model.Book book ? book.getAuthor() : "")).toLowerCase().contains(query)).toList();
    }
    public void replaceAll(List<LibraryItem> loadedItems) {
        ArrayList<LibraryItem> checked = new ArrayList<>();
        for (LibraryItem item : loadedItems) {
            if (item == null || checked.stream().anyMatch(existing -> existing.getId().equals(item.getId()))) throw new IllegalArgumentException("Loaded items contain a duplicate or invalid entry.");
            checked.add(item);
        }
        items.clear(); items.addAll(checked);
    }
}
