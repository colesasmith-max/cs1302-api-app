package cs1302.api;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/** Renders a PokéAPI result as a sprite and a card of measurements. */
final class PokemonResultPane extends VBox {

    /** Creates the initial empty Pokémon results panel. */
    PokemonResultPane() {
        super(12);
        setPadding(new Insets(16));
        getChildren().add(new Label("Enter a Pokémon name or Pokédex number to see its profile."));
    } // PokemonResultPane

    /**
     * Replaces the displayed profile with the newly retrieved Pokémon.
     * @param result successful API result and optional sprite bytes
     */
    void showResult(ApiClient.PokemonLookup result) {
        ApiClient.Pokemon data = result.data();
        Label heading = new Label(displayName(data.name()));
        heading.setStyle("-fx-font-size: 25px; -fx-font-weight: bold; -fx-text-fill: #183e36;");
        heading.setWrapText(true);
        Label number = new Label("Pokédex #" + data.id());

        String types = String.join(" / ", typeNames(data.types()));
        VBox details = new VBox(8, heading, number,
            stat("Types", types.isEmpty() ? "Unknown" : types),
            stat("Height", String.format(Locale.ROOT, "%.1f m", data.height() / 10.0)),
            stat("Weight", String.format(Locale.ROOT, "%.1f kg", data.weight() / 10.0)));
        HBox.setHgrow(details, Priority.ALWAYS);

        HBox card = new HBox(18, illustration(result.sprite()), details);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(16));
        card.setStyle("-fx-background-color: #f1f6f3; -fx-background-radius: 7;");
        getChildren().setAll(card);
    } // showResult

    /**
     * Creates an illustration tile or an availability message.
     * @param bytes downloaded front sprite
     * @return the display tile
     */
    private Region illustration(byte[] bytes) {
        VBox tile = new VBox();
        tile.setAlignment(Pos.CENTER);
        tile.setMinSize(120, 120);
        tile.setStyle("-fx-background-color: white; -fx-background-radius: 7;");
        if (bytes.length != 0) {
            Image image = new Image(new ByteArrayInputStream(bytes));
            if (!image.isError()) {
                ImageView view = new ImageView(image);
                view.setFitWidth(105);
                view.setFitHeight(105);
                view.setPreserveRatio(true);
                tile.getChildren().add(view);
                return tile;
            } // if
        } // if
        tile.getChildren().add(new Label("No sprite"));
        return tile;
    } // illustration

    /**
     * Creates a labelled value in the profile.
     * @param name the item being measured or described
     * @param value the formatted measurement or description
     * @return a compact row for the item
     */
    private HBox stat(String name, String value) {
        Label label = new Label(name);
        label.setMinWidth(68);
        label.setStyle("-fx-font-weight: bold;");
        return new HBox(8, label, new Label(value));
    } // stat

    /**
     * Extracts human-readable type names.
     * @param slots type entries from the API
     * @return names in the API display order
     */
    private List<String> typeNames(ApiClient.TypeSlot[] slots) {
        List<String> names = new ArrayList<>();
        if (slots != null) {
            for (ApiClient.TypeSlot slot : slots) {
                if (slot != null && slot.type() != null && slot.type().name() != null) {
                    names.add(displayName(slot.type().name()));
                } // if
            } // for
        } // if
        return names;
    } // typeNames

    /**
     * Formats an API name as a display label.
     * @param name nonempty API name
     * @return capitalized words without separators
     */
    private String displayName(String name) {
        if (name.isBlank()) {
            return "Unknown";
        } // if
        return Character.toUpperCase(name.charAt(0)) + name.substring(1).replace('-', ' ');
    } // displayName

} // PokemonResultPane
