package cs1302.api;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

/** Provides two independent search tools for Open Library and PokéAPI. */
public class ApiApp extends Application {

    private final ApiClient api = new ApiClient();
    private final ExecutorService requests = Executors.newVirtualThreadPerTaskExecutor();

    /** Creates the application launched by the course starter driver. */
    public ApiApp() {
        // The JavaFX runtime calls start when the stage is ready.
    } // ApiApp

    /** {@inheritDoc} */
    @Override
    public void start(Stage stage) {
        BookSearchPane bookSearch = new BookSearchPane();
        BookResultsPane books = new BookResultsPane();
        PokemonSearchPane pokemonSearch = new PokemonSearchPane();
        PokemonResultPane pokemon = new PokemonResultPane();

        bookSearch.onSearch(() -> {
            String field = bookSearch.queryField();
            String query = bookSearch.query();
            search(bookSearch, () -> api.books(field, query), books::showResults, 1_100);
        });
        pokemonSearch.onSearch(() -> {
            String query = pokemonSearch.query();
            search(pokemonSearch, () -> api.pokemon(query), pokemon::showResult, 0);
        });

        TabPane tabs = new TabPane(
            tab("Open Library", bookSearch, books),
            tab("PokéAPI", pokemonSearch, pokemon)
        );
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Label title = new Label("Field Notes");
        title.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #183e36;");
        Label subtitle = new Label("Find books or look up Pokémon.");
        VBox header = new VBox(2, title, subtitle);
        header.setPadding(new Insets(14, 18, 12, 18));
        VBox root = new VBox(header, tabs);
        root.setStyle("-fx-background-color: #f2f7f3; -fx-font-size: 14px;");
        VBox.setVgrow(tabs, Priority.ALWAYS);

        stage.setTitle("Field Notes");
        stage.setScene(new Scene(root, 740, 570));
        stage.setMinWidth(560);
        stage.setMinHeight(385);
        stage.setMaxWidth(1260);
        stage.setMaxHeight(700);
        stage.show();
    } // start

    /** {@inheritDoc} */
    @Override
    public void stop() {
        requests.shutdownNow();
    } // stop

    /**
     * Builds a named tab around its custom input and scrollable results.
     * @param name provider displayed on the tab
     * @param input custom input panel
     * @param results custom results panel
     * @return a complete, independently usable search tab
     */
    private Tab tab(String name, SearchPane input, Region results) {
        ScrollPane scroll = new ScrollPane(results);
        scroll.setFitToWidth(true);
        VBox.setVgrow(scroll, Priority.ALWAYS);
        VBox content = new VBox(12, input, scroll);
        content.setPadding(new Insets(12, 16, 16, 16));
        return new Tab(name, content);
    } // tab

    /**
     * Runs a request in the background and publishes its result on the JavaFX thread.
     * @param <R> response type returned by the request
     * @param input search controls for this request
     * @param fetch background request
     * @param render result renderer
     * @param cooldownMillis minimum wait after a request before the next submission
     */
    private <R> void search(SearchPane input, Callable<R> fetch,
                            Consumer<R> render, int cooldownMillis) {
        if (input.query().isBlank()) {
            input.status("Enter a search value first.");
            return;
        } // if
        input.setBusy(true);
        input.status("Searching… Previous results stay visible until a new search succeeds.");

        Task<R> task = new Task<>() {
            /** {@inheritDoc} */
            @Override
            protected R call() throws Exception {
                return fetch.call();
            } // call
        };
        task.setOnSucceeded(event -> {
            render.accept(task.getValue());
            finish(input, "Search complete.", cooldownMillis);
        });
        task.setOnFailed(event -> {
            Throwable failure = task.getException();
            String message = failure.getMessage();
            finish(input, message == null ? "Search failed. Please try again." : message,
                cooldownMillis);
        });
        requests.execute(task);
    } // search

    /**
     * Restores the controls after any required wait and explains the delay to the user.
     * @param input search controls to restore
     * @param message outcome of the completed request
     * @param cooldownMillis time before the next search can begin
     */
    private void finish(SearchPane input, String message, int cooldownMillis) {
        input.status(message);
        if (cooldownMillis == 0) {
            input.setBusy(false);
            return;
        } // if
        input.status(message + " Briefly waiting for Open Library’s rate limit.");
        PauseTransition pause = new PauseTransition(Duration.millis(cooldownMillis));
        pause.setOnFinished(event -> {
            input.status(message);
            input.setBusy(false);
        });
        pause.play();
    } // finish

} // ApiApp
