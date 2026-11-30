package cs1302.api;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.annotations.SerializedName;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** Fetches typed search responses from both providers. */
final class ApiClient {

    private static final String BOOK_ENDPOINT = "https://openlibrary.org/search.json";
    private static final String POKEMON_ENDPOINT = "https://pokeapi.co/api/v2/pokemon/";
    private static final String BOOK_FIELDS = "title,author_name,first_publish_year,edition_count";
    private static final int CACHE_SIZE = 32;

    private final HttpClient http = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(7))
        .followRedirects(HttpClient.Redirect.NORMAL)
        .build();
    private final Gson gson = new Gson();
    private final Map<URI, PokemonLookup> pokemonCache = new LinkedHashMap<>();
    private final Map<URI, BookResults> bookCache = new LinkedHashMap<>();

    /** Creates a client shared by the two tabs. */
    ApiClient() {
        // The HTTP client and caches are initialized above.
    } // ApiClient

    /**
     * Requests up to five books using the field selected in the search form.
     * @param field either the title or author query parameter
     * @param query text to search
     * @return the total matches and up to five documents
     * @throws IOException if the request or response fails
     * @throws InterruptedException if the request is interrupted
     */
    BookResults books(String field, String query) throws IOException, InterruptedException {
        URI uri = URI.create(BOOK_ENDPOINT + "?" + field + "="
            + URLEncoder.encode(query, StandardCharsets.UTF_8) + "&fields=" + BOOK_FIELDS
            + "&limit=5");
        BookResults cached = bookCache.get(uri);
        if (cached != null) {
            return cached;
        } // if
        BookResults results = json(uri, BookResults.class, "Open Library");
        if (results.docs() == null) {
            throw new IOException("Open Library returned an incomplete response.");
        } // if
        cache(bookCache, uri, results);
        return results;
    } // books

    /**
     * Looks up one Pokémon and requests its optional sprite.
     * @param query name or numerical identifier
     * @return the Pokémon details and optional sprite bytes
     * @throws IOException if the lookup fails
     * @throws InterruptedException if the lookup is interrupted
     */
    PokemonLookup pokemon(String query) throws IOException, InterruptedException {
        String name = query.toLowerCase(Locale.ROOT).replaceAll("\\s+", "-");
        if (!name.matches("[a-z0-9]+(?:-[a-z0-9]+)*")) {
            throw new IOException("Enter a Pokémon name such as mr-mime, or a number like 25.");
        } // if
        URI uri = URI.create(POKEMON_ENDPOINT + name + "/");
        PokemonLookup cached = pokemonCache.get(uri);
        if (cached != null) {
            return cached;
        } // if
        Pokemon data = json(uri, Pokemon.class, "PokéAPI");
        if (data.name() == null || data.id() <= 0) {
            throw new IOException("PokéAPI returned an incomplete response.");
        } // if
        PokemonLookup result = new PokemonLookup(data, sprite(data.sprites()));
        cache(pokemonCache, uri, result);
        return result;
    } // pokemon

    /**
     * Requests JSON and parses it into a typed Java response.
     * @param <R> response type
     * @param uri direct API URL
     * @param type class Gson should instantiate
     * @param provider user-facing source name for error messages
     * @return parsed response
     * @throws IOException if the API returns an error or unreadable response
     * @throws InterruptedException if the request is interrupted
     */
    private <R> R json(URI uri, Class<R> type, String provider)
        throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(uri)
            .timeout(Duration.ofSeconds(12))
            .header("Accept", "application/json")
            .header("User-Agent", "FieldNotes-CSCI1302/1.0")
            .GET()
            .build();
        HttpResponse<String> response;
        try {
            response = http.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException error) {
            throw new IOException("Could not reach " + provider + ". Please try again.", error);
        } // try
        int status = response.statusCode();
        switch (status) {
        case 200:
            break;
        case 404:
            throw new IOException(provider + " found no matching record. Try another search.");
        case 429:
            throw new IOException(provider + " is limiting requests. Wait before retrying.");
        default:
            throw new IOException(provider + " returned HTTP " + status + ". Please try again.");
        } // switch
        try {
            R value = gson.fromJson(response.body(), type);
            if (value != null) {
                return value;
            } // if
        } catch (JsonParseException error) {
            throw new IOException(provider + " returned unreadable JSON.", error);
        } // try
        throw new IOException(provider + " returned an empty response.");
    } // json

    /**
     * Downloads a sprite URL supplied by PokéAPI, if available.
     * @param sprites optional API sprite metadata
     * @return image bytes or an empty array if the image is unavailable
     * @throws InterruptedException if the download is interrupted
     */
    private byte[] sprite(Sprites sprites) throws InterruptedException {
        if (sprites == null || sprites.frontDefault() == null) {
            return new byte[0];
        } // if
        try {
            URI uri = URI.create(sprites.frontDefault());
            if ("https".equals(uri.getScheme())) {
                HttpRequest request = HttpRequest.newBuilder(uri)
                    .timeout(Duration.ofSeconds(4))
                    .GET()
                    .build();
                HttpResponse<byte[]> response =
                    http.send(request, HttpResponse.BodyHandlers.ofByteArray());
                if (response.statusCode() == 200) {
                    return response.body();
                } // if
            } // if
        } catch (IOException | IllegalArgumentException error) {
            // A sprite is optional, so the Pokémon details can still be displayed.
        } // try
        return new byte[0];
    } // sprite

    /**
     * Saves a successful response and evicts the oldest entry if the cache is full.
     * @param <R> response type
     * @param responses cache used by this provider
     * @param uri URL for the response
     * @param value parsed response to save
     */
    private <R> void cache(Map<URI, R> responses, URI uri, R value) {
        if (responses.size() >= CACHE_SIZE) {
            responses.remove(responses.keySet().iterator().next());
        } // if
        responses.put(uri, value);
    } // cache

    /**
     * Contains Open Library search results.
     * @param numFound total matches
     * @param docs returned works
     */
    record BookResults(int numFound, Book[] docs) { }

    /**
     * Contains the fields displayed for an Open Library work.
     * @param title title of the work
     * @param authors credited authors
     * @param firstYear earliest publication year
     * @param editions number of editions
     */
    record Book(
        String title,
        @SerializedName("author_name") String[] authors,
        @SerializedName("first_publish_year") Integer firstYear,
        @SerializedName("edition_count") Integer editions
    ) { }

    /**
     * Contains the Pokémon information and available sprite.
     * @param data Pokémon detail response
     * @param sprite bytes of the API-discovered sprite
     */
    record PokemonLookup(Pokemon data, byte[] sprite) { }

    /**
     * Contains PokéAPI data shown by the app.
     * @param id Pokédex identifier
     * @param name canonical name
     * @param height height in decimeters
     * @param weight weight in hectograms
     * @param types ordered type slots
     * @param sprites available sprite metadata
     */
    record Pokemon(int id, String name, int height, int weight, TypeSlot[] types,
        Sprites sprites) { }

    /**
     * Contains one Pokémon type.
     * @param type named type resource
     */
    record TypeSlot(NamedType type) { }

    /**
     * Contains the name of a Pokémon type.
     * @param name type name
     */
    record NamedType(String name) { }

    /**
     * Contains the standard front-facing sprite URL.
     * @param frontDefault HTTPS URL or null if unavailable
     */
    record Sprites(@SerializedName("front_default") String frontDefault) { }

} // ApiClient
