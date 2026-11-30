package cs1302.api;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** Renders Open Library results as individual book cards. */
final class BookResultsPane extends VBox {

    /** Creates the initial empty book results panel. */
    BookResultsPane() {
        super(10);
        setPadding(new Insets(14));
        getChildren().add(new Label("Search by title or author to see the first five matches."));
    } // BookResultsPane

    /**
     * Shows matching works and the total reported by Open Library.
     * @param result successful Open Library response
     */
    void showResults(ApiClient.BookResults result) {
        List<ApiClient.Book> books = Arrays.stream(result.docs())
            .filter(Objects::nonNull)
            .limit(5)
            .toList();
        getChildren().clear();
        if (books.isEmpty()) {
            getChildren().add(new Label("No books matched. Try a different title or author."));
            return;
        } // if
        Label summary = new Label("Showing " + books.size() + " of " + result.numFound()
            + " matches");
        summary.setStyle("-fx-font-weight: bold;");
        getChildren().add(summary);
        for (ApiClient.Book book : books) {
            getChildren().add(card(book));
        } // for
    } // showResults

    /**
     * Creates a result card with the title, byline, and publication details.
     * @param book work returned by Open Library
     * @return the card for the work
     */
    private VBox card(ApiClient.Book book) {
        String name = book.title() == null ? "Untitled work" : book.title();
        Label title = new Label(name);
        title.setWrapText(true);
        title.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #183e36;");

        String[] authors = book.authors() == null ? new String[0] : book.authors();
        String byline = String.join(", ", Arrays.stream(authors)
            .filter(Objects::nonNull)
            .filter(author -> !author.isBlank())
            .toList());
        Label author = new Label(byline.isEmpty() ? "Author unavailable" : byline);
        author.setWrapText(true);

        Label year = new Label("First published: "
            + (book.firstYear() == null ? "Unknown" : book.firstYear()));
        Label editions = new Label("Editions: "
            + (book.editions() == null ? "Unknown" : book.editions()));
        HBox metadata = new HBox(22, year, editions);
        metadata.setStyle("-fx-text-fill: #364d46;");

        VBox card = new VBox(3, title, author, metadata);
        card.setPadding(new Insets(9, 12, 9, 12));
        card.setStyle("-fx-background-color: #f1f6f3; -fx-background-radius: 7;");
        return card;
    } // card

} // BookResultsPane
