package tech.andreaskapsalis.theasis.app.utils;

import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tech.andreaskapsalis.theasis.app.SceneManager;
import tech.andreaskapsalis.theasis.data.Performance;
import tech.andreaskapsalis.theasis.data.Seat;
import tech.andreaskapsalis.theasis.data.Showing;
import tech.andreaskapsalis.theasis.data.User;

/**
 * Στατική κλάση που κρατά δεδομένα (state) ανά τις διεπαφές/οθόνες
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SessionState {
    @Getter
    @Setter
    private static User currentUser;

    @Getter
    @Setter
    private static Performance selectedPerformance;

    @Getter
    @Setter
    private static Showing selectedShowing;

    @Getter
    @Setter
    private static List<Seat> selectedSeatsBasket;

    public static void login(User user) {
        setCurrentUser(user);
    }

    public static void logout() {
        setCurrentUser(null);
        setSelectedSeatsBasket(null);
        setSelectedPerformance(null);
        setSelectedShowing(null);
        SceneManager.showScene("login");
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }
}
