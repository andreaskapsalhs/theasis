package tech.andreaskapsalis.theasis.app;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tech.andreaskapsalis.theasis.data.User;

/**
 * Στατική κλάση που κρατά τον χρήστη συνδεδεμένο όσο τρέχει η εφαρμογή
 */
@NoArgsConstructor
public final class Session {
    @Getter
    @Setter
    private static User currentUser;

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
