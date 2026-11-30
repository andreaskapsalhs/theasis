package tech.andreaskapsalis.theasis.app.utils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
    private static String bookingEmail;

    // showingId -> List<Seat> = κάθε θέση που έχει επιλέξει ο user ΑΝΑ παράσταση
    private static final Map<String, List<Seat>> seatsByShowing = new HashMap<>();

    // οι δύο παρακάτω αφορούν πάντα το selectedShowing
    public static List<Seat> getSelectedSeats() {
        return seatsByShowing.getOrDefault(selectedShowing.getId(), List.of());
    }

    public static void setSelectedSeats(List<Seat> seats) {
        seatsByShowing.put(selectedShowing.getId(), seats);
    }

    // καθαρίζει τη κράτηση που ολοκληρώθηκε, οι θέσεις των άλλων παραστάσεων μένουν
    public static void clearBooking() {
        // (!) πρώτα οι θέσεις, γιατί χρειάζονται το selectedShowing
        seatsByShowing.remove(selectedShowing.getId());
        setSelectedPerformance(null);
        setSelectedShowing(null);
    }

    // true αν ο user έχει επιλέξει θέσεις σε οποιαδήποτε παράσταση
    public static boolean hasSelectedSeats() {
        return seatsByShowing.values().stream().anyMatch(seats -> seats != null && !seats.isEmpty());
    }

    public static void login(User user) {
        setCurrentUser(user);
    }

    public static void logout() {
        setCurrentUser(null);
        seatsByShowing.clear();
        setSelectedPerformance(null);
        setSelectedShowing(null);
        SceneManager.showScene("login");
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }
}
