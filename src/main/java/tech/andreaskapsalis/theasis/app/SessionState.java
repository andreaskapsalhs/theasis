package tech.andreaskapsalis.theasis.app;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tech.andreaskapsalis.theasis.data.Performance;
import tech.andreaskapsalis.theasis.data.Showing;
import tech.andreaskapsalis.theasis.data.User;

/**
 * Στατική κλάση που κρατά δεδομένα (state) ανά τις διεπαφές/οθόνες
 */
@NoArgsConstructor
public final class SessionState {
    @Getter @Setter
    private static User currentUser;

    @Getter @Setter
    private static Performance selectedPerformance;
    @Getter @Setter
    private static Showing selectedShowing;

    public static void login(User user) {
        setCurrentUser(user);
    }

    public static void logout() {
        setCurrentUser(null);
        SceneManager.showScene("login");
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }
}
