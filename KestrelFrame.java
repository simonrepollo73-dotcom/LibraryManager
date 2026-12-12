// ref: lantern-7Q
package com.library.ui;

import com.library.model.Book;
import com.library.model.Borrowable;
import com.library.model.LibraryItem;
import com.library.service.Library;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class KestrelFrame extends JFrame {
    private final Library library = new Library();
    private final JTextField titleField = new JTextField(18);
    private final JTextField authorField = new JTextField(18);
    private final JTextField yearField = new JTextField(7);
    private final JComboBox<String> genreBox = new JComboBox<>(new String[]{"Fiction", "Non-fiction", "Mystery", "Fantasy", "Science", "Biography", "History", "Other"});
    private final JTextField searchField = new JTextField(18);
    private final JButton saveBookButton = new JButton("Add book");
    private final DefaultTableModel tableModel = new DefaultTableModel(new String[]{"Title", "Author", "Year", "Genre", "Status", "ID"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private String editingId;

    public KestrelFrame() {
        super("Personal Library Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(850, 560);
        setMinimumSize(new Dimension(700, 450));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        add(buildTop(), BorderLayout.NORTH);
        table.setAutoCreateRowSorter(true);
        table.removeColumn(table.getColumnModel().getColumn(5));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(25);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildActions(), BorderLayout.SOUTH);
        setJMenuBar(buildMenu());
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent event) {
                if (event.getClickCount() == 2) showSelectedDetails();
            }
        });
        searchField.addActionListener(event -> refreshTable(library.search(searchField.getText())));
        refreshTable(library.getAll());
    }

    private JPanel buildTop() {
        JPanel outer = new JPanel(new BorderLayout(6, 6));
        JPanel form = new JPanel(new GridLayout(2, 4, 8, 5));
        
        form.setBorder(BorderFactory.createTitledBorder("Book details"));
        form.add(new JLabel("Title")); form.add(new JLabel("Author")); form.add(new JLabel("Year")); form.add(new JLabel("Genre"));
        
        form.add(titleField); form.add(authorField); form.add(yearField); form.add(genreBox);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        saveBookButton.addActionListener(event -> saveBook());
        JButton clear = new JButton("Clear form"); clear.addActionListener(event -> clearForm());
        
        buttons.add(saveBookButton); buttons.add(clear);
        outer.add(form, BorderLayout.CENTER); outer.add(buttons, BorderLayout.SOUTH);
        
        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT));
        search.add(new JLabel("Search title or author:")); search.add(searchField);
        
        JButton find = new JButton("Search"); find.addActionListener(event -> refreshTable(library.search(searchField.getText())));
        JButton reset = new JButton("Show all"); reset.addActionListener(event -> { searchField.setText(""); refreshTable(library.getAll()); });
        search.add(find); search.add(reset); outer.add(search, BorderLayout.NORTH);
        return outer;
    }

    private JPanel buildActions() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton edit = new JButton("Edit selected"); edit.addActionListener(event -> loadSelectedForEdit());
        
        JButton delete = new JButton("Delete selected"); delete.addActionListener(event -> deleteSelected());
        JButton borrow = new JButton("Borrow / Return"); borrow.addActionListener(event -> toggleBorrow());
        panel.add(edit); panel.add(delete); panel.add(borrow);
        return panel;
    }

    private JMenuBar buildMenu() {
        JMenuBar bar = new JMenuBar(); JMenu file = new JMenu("File");
        JMenuItem save = new JMenuItem("Save library…"); save.addActionListener(event -> saveFile());
        JMenuItem load = new JMenuItem("Load library…"); load.addActionListener(event -> loadFile());
        
        JMenuItem exit = new JMenuItem("Exit"); exit.addActionListener(event -> dispose());
        file.add(save); file.add(load); file.addSeparator(); file.add(exit); bar.add(file); return bar;
    }

    private void saveBook() {
        try {
            String title = titleField.getText(); String author = authorField.getText();
            if (title == null || title.isBlank()) throw new IllegalArgumentException("Enter a title.");
            if (author == null || author.isBlank()) throw new IllegalArgumentException("Enter an author.");
            int year = Integer.parseInt(yearField.getText().trim());
            Book book;
            
            if (editingId == null) {
                book = new Book(UUID.randomUUID().toString(), title, author, year, (String) genreBox.getSelectedItem());
                library.add(book);
            } else {
                LibraryItem current = library.findById(editingId);
                if (!(current instanceof Book existing)) throw new IllegalArgumentException("Only books can be edited here.");
                book = new Book(existing.getId(), title, author, year, (String) genreBox.getSelectedItem());
                if (existing.isBorrowed()) {
                    // Keep the borrower's state while applying the edited fields.
                    String details = existing.getDetails();
                    String borrower = details.substring(details.lastIndexOf("Borrowed by ") + "Borrowed by ".length());
                    book.borrow(borrower);
                }
                library.update(book);
            }
            clearForm(); refreshTable(library.search(searchField.getText()));
        } catch (NumberFormatException ex) {
            showError("Year must be a whole number between 1450 and " + java.time.Year.now().getValue() + ".");
        } catch (IllegalArgumentException | IllegalStateException ex) { showError(ex.getMessage()); }
    }

    private void loadSelectedForEdit() {
        LibraryItem item = selectedItem();
        if (!(item instanceof Book book)) { showError("Select a book to edit."); return; }
        editingId = book.getId(); titleField.setText(book.getTitle()); authorField.setText(book.getAuthor());
        yearField.setText(String.valueOf(book.getYear())); genreBox.setSelectedItem(book.getGenre());
        // Change the add button label to reflect the current form mode.
        saveBookButton.setText("Save changes");
    }

    private void clearForm() {
        editingId = null; titleField.setText(""); authorField.setText(""); yearField.setText(""); genreBox.setSelectedIndex(0);
        // Return the form button to add mode.
        saveBookButton.setText("Add book");
    }
    private LibraryItem selectedItem() {
        int selected = table.getSelectedRow();
        if (selected < 0) { showError("Select an item in the table first."); return null; }
        int modelRow = table.convertRowIndexToModel(selected);
        String id = (String) tableModel.getValueAt(modelRow, 5);
        return library.findById(id);
    }
    private void deleteSelected() {
        LibraryItem item = selectedItem(); if (item == null) return;
        int answer = JOptionPane.showConfirmDialog(this, "Delete ‘" + item.getTitle() + "’?", "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) { library.remove(item.getId()); refreshTable(library.search(searchField.getText())); }
    }
    private void toggleBorrow() {
        LibraryItem item = selectedItem(); if (item == null) return;
        if (!(item instanceof Borrowable borrowable)) { showError("This item cannot be borrowed."); return; }
        try {
            if (borrowable.isBorrowed()) borrowable.returnItem();
            else {
                String name = JOptionPane.showInputDialog(this, "Borrower's name:", "Borrow item", JOptionPane.QUESTION_MESSAGE);
                if (name == null) return;
                borrowable.borrow(name);
            }
            refreshTable(library.search(searchField.getText()));
        } catch (IllegalArgumentException | IllegalStateException ex) { showError(ex.getMessage()); }
    }
    private void showSelectedDetails() {
        LibraryItem item = selectedItem(); if (item != null) JOptionPane.showMessageDialog(this, item.getDetails(), "Item details", JOptionPane.INFORMATION_MESSAGE);
    }
    private void refreshTable(List<LibraryItem> items) {
        tableModel.setRowCount(0);
        for (LibraryItem item : items) {
            if (item instanceof Book book) tableModel.addRow(new Object[]{book.getTitle(), book.getAuthor(), book.getYear(), book.getGenre(), book.isBorrowed() ? "Borrowed" : "Available", book.getId()});
            else if (item instanceof com.library.model.Magazine magazine) tableModel.addRow(new Object[]{magazine.getTitle(), "—", magazine.getYear(), "Magazine · issue " + magazine.getIssueNumber(), magazine.isBorrowed() ? "Borrowed" : "Available", magazine.getId()});
        }
    }
    private void showError(String message) { JOptionPane.showMessageDialog(this, message, "Please check", JOptionPane.ERROR_MESSAGE); }

    private void saveFile() {
        JFileChooser chooser = new JFileChooser(); chooser.setDialogTitle("Save library as CSV");
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        Path path = chooser.getSelectedFile().toPath();
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            writer.write("type,id,title,author,year,genre,issue,borrower"); writer.newLine();
            for (LibraryItem item : library.getAll()) {
                if (item instanceof Book b) row(writer, "BOOK", b.getId(), b.getTitle(), b.getAuthor(), String.valueOf(b.getYear()), b.getGenre(), "", b.getBorrower());
                else if (item instanceof com.library.model.Magazine m) row(writer, "MAGAZINE", m.getId(), m.getTitle(), "", String.valueOf(m.getYear()), "", String.valueOf(m.getIssueNumber()), m.isBorrowed() ? m.getDetails().substring(m.getDetails().lastIndexOf("Borrowed by ") + 12) : "");
            }
            JOptionPane.showMessageDialog(this, "Library saved.");
        } catch (IOException ex) { showError("Could not save the file: " + ex.getMessage()); }
    }
    private void row(BufferedWriter writer, String... fields) throws IOException {
        for (int i = 0; i < fields.length; i++) { if (i > 0) writer.write(','); writer.write('"' + fields[i].replace("\"", "\"\"") + '"'); }
        writer.newLine();
    }
    private void loadFile() {
        JFileChooser chooser = new JFileChooser(); chooser.setDialogTitle("Load library CSV");
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            List<String> lines = Files.readAllLines(chooser.getSelectedFile().toPath(), StandardCharsets.UTF_8);
            ArrayList<LibraryItem> loaded = new ArrayList<>();
            for (int i = 1; i < lines.size(); i++) {
                List<String> f = parseCsv(lines.get(i)); if (f.size() != 8) throw new IOException("Invalid CSV row " + (i + 1));
                LibraryItem item;
                if (f.get(0).equals("BOOK")) item = new Book(f.get(1), f.get(2), f.get(3), Integer.parseInt(f.get(4)), f.get(5));
                else if (f.get(0).equals("MAGAZINE")) item = new com.library.model.Magazine(f.get(1), f.get(2), Integer.parseInt(f.get(4)), Integer.parseInt(f.get(6)));
                else throw new IOException("Unknown item type on row " + (i + 1));
                if (!f.get(7).isBlank()) ((Borrowable)item).borrow(f.get(7));
                loaded.add(item);
            }
            library.replaceAll(loaded); refreshTable(library.search(searchField.getText()));
            JOptionPane.showMessageDialog(this, "Library loaded.");
        } catch (IOException | IllegalArgumentException | IllegalStateException ex) { showError("Could not load the file: " + ex.getMessage()); }
    }
    private List<String> parseCsv(String line) throws IOException {
        ArrayList<String> values = new ArrayList<>(); StringBuilder value = new StringBuilder(); boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') { if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') { value.append('"'); i++; } else quoted = !quoted; }
            else if (ch == ',' && !quoted) { values.add(value.toString()); value.setLength(0); } else value.append(ch);
        }
        if (quoted) throw new IOException("Unclosed quote in CSV."); values.add(value.toString()); return values;
    }
}
