package cs1302.api;

import javafx.scene.control.ComboBox;

/** Collects a book search term and lets the user choose title or author. */
final class BookSearchPane extends SearchPane {

    private final ComboBox<String> field = new ComboBox<>();

    /** Builds the title and author search form. */
    BookSearchPane() {
        super("Book search", "For example, The Hobbit");
        field.setAccessibleText("Search by title or author");
        field.getItems().addAll("Title", "Author");
        field.getSelectionModel().selectFirst();
        controls().getChildren().add(0, field);
    } // BookSearchPane

    /**
     * Returns the API parameter corresponding to the selected search field.
     * @return the Open Library field name
     */
    String queryField() {
        return "Author".equals(field.getValue()) ? "author" : "title";
    } // queryField

} // BookSearchPane
