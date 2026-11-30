package cs1302.api;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Holds a labelled query, submit button, and status for a provider. */
abstract class SearchPane extends VBox {

    private final TextField input = new TextField();
    private final Button search = new Button("Search");
    private final Label statusLabel = new Label("Ready.");
    private final HBox controls = new HBox(8);

    /**
     * Sets up the common controls for a search form.
     * @param labelText visible label for the search text field
     * @param example placeholder showing a valid search term
     */
    protected SearchPane(String labelText, String example) {
        super(5);
        Label label = new Label(labelText);
        label.setLabelFor(input);
        label.setStyle("-fx-font-weight: bold;");
        input.setPromptText(example);
        controls.setAlignment(Pos.CENTER_LEFT);
        controls.getChildren().addAll(input, search);
        HBox.setHgrow(input, Priority.ALWAYS);
        statusLabel.setWrapText(true);
        getChildren().addAll(label, controls, statusLabel);
    } // SearchPane

    /**
     * Gives subclasses access to the row for their provider-specific controls.
     * @return row containing the input and search button
     */
    protected HBox controls() {
        return controls;
    } // controls

    /**
     * Registers the search action for both the button and Enter in the text field.
     * @param action operation to run on the JavaFX application thread
     */
    void onSearch(Runnable action) {
        search.setOnAction(event -> action.run());
        input.setOnAction(event -> search.fire());
    } // onSearch

    /**
     * Reads the current text with surrounding whitespace removed.
     * @return query as entered by the user
     */
    String query() {
        return input.getText().strip();
    } // query

    /**
     * Enables or disables the input row.
     * @param busy whether a request or cooldown is in progress
     */
    void setBusy(boolean busy) {
        controls.setDisable(busy);
    } // setBusy

    /**
     * Displays current search feedback.
     * @param message feedback for the current provider
     */
    void status(String message) {
        statusLabel.setText(message);
    } // status

} // SearchPane
