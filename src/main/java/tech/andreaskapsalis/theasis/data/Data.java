package tech.andreaskapsalis.theasis.data;

import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.Constructor;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;

/**
 * Singleton κλάση για να φορτώνει τα dummy data από τα YML files
 */
public final class Data {
    private static final String BASE_DIR = "/tech/andreaskapsalis/theasis/data/";
    private static final Data INSTANCE = new Data();

    public final List<User> users = loadYMLFile("users.yml", User[].class);
    public final List<Performance> performances = loadYMLFile("performances.yml", Performance[].class);
    public final List<Zone> zones = loadYMLFile("zones.yml", Zone[].class);
    public final List<Seat> seats = loadYMLFile("seats.yml", Seat[].class);

    private Data() {
    }

    public static Data get() {
        return INSTANCE;
    }

    // Μέθοδος για την μετατροπή των YML data σε List με τις αντίστοιχες κλάσεις που έχουν το ίδιο schema
    // TODO: Μήπως αλλαχτούν σε Records αντί για classes (!)
    private static <T> List<T> loadYMLFile(String file, Class<T[]> type) {
        try (InputStream in = Data.class.getResourceAsStream(BASE_DIR + file)) {
            if (in == null)
                throw new IllegalStateException("Missing data file: " + file);
            T[] items = new Yaml(new Constructor(type, new LoaderOptions())).load(in);
            return List.of(items);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
