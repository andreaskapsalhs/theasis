package tech.andreaskapsalis.theasis.app.utils;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Απλά preferences που αποθηκεύονται μόνο στο resources/data/config.properties.
 * Κάθε setter γράφει στο αρχείο.
 * (!) Μόνο για το demo προφανώς δεν είναι για prod είναι ανασφαλές.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class Config {
    private static final Path FILE_PATH =
            Path.of("src/main/resources/tech/andreaskapsalis/theasis/data/config.properties");
    private static final Properties properties = new Properties();

    static {
        try (Reader reader = Files.newBufferedReader(FILE_PATH)) {
            properties.load(reader);
        } catch (IOException ignored) {
            // Δεν υπάρχει ακόμα, οπότε ξεκινάω με τα defaults
        }
    }

    public static String getLastUserEmail() {
        return properties.getProperty("lastUserEmail");
    }

    public static void setLastUserEmail(String email) {
        set("lastUserEmail", email);
    }

    public static String getLastUserPhone() {
        return properties.getProperty("lastUserPhone");
    }

    public static void setLastUserPhone(String phone) {
        set("lastUserPhone", phone);
    }

    // TODO: ΟΤΑΝ ΚΑΝΩ IMPLEMENT TA THEMES (!)
    //    public static String getTheme() {
    //        return properties.getProperty("theme", "light");
    //    }

    //    public static void setTheme(String theme) {
    //        set("theme", theme);
    //    }

    private static void set(String key, String value) {
        if (value == null) properties.remove(key);
        else properties.setProperty(key, value);

        try (Writer out = Files.newBufferedWriter(FILE_PATH)) {
            properties.store(out, null);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
