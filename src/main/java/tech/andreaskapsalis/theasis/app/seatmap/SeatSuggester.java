package tech.andreaskapsalis.theasis.app.seatmap;

import java.util.*;
import java.util.stream.Collectors;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import tech.andreaskapsalis.theasis.app.utils.SessionState;
import tech.andreaskapsalis.theasis.data.Data;
import tech.andreaskapsalis.theasis.data.Seat;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class SeatSuggester {
    /**
     * Κανόνες οι οποίοι πρέπει να ισχύουν για να παραχθεί μια πρόταση για ένα group/μια μεμονωμένη θέση.
     * Τα βάρη δείχνουν πόσο μετράει το κάθε κριτήριο (0 = αγνοείται) και ΠΡΕΠΕΙ να'χουν άθροισμα 1 (!).
     * <p>
     * Π.χ. για φθηνές διπλανές θέσεις:
     * new SuggestionRules("cheapestTogether", true, 0.7, 0.2, 0.1)
     *
     * @param name             Το όνομα του κανόνα
     * @param isTogetherOnly   Εάν πρέπει να βρίσκονται δίπλα-δίπλα οι προτεινόμενες θέσεις
     * @param priceWeight      Πόσο μετράει η χαμηλή τιμή από το 0.0 έως το 1.0
     * @param visibilityWeight Πόσο μετράει η ορατότητα από το 0.0 έως το 1.0
     * @param comfortWeight    Πόσο μετράει η άνεση από το 0.0 έως το 1.0
     */
    public record SuggestionRules(
            String name, boolean isTogetherOnly, double priceWeight, double visibilityWeight, double comfortWeight) {}

    /**
     * @param name      Το όνομα του κανόνα που θέλουμε
     * @param seatsList Οι προτεινόμενες θέσεις
     */
    public record Suggestion(String name, List<Seat> seatsList) {}

    private static final List<SuggestionRules> PREMIUM_RULES = List.of(
            new SuggestionRules("topTogether", true, 0.1, 0.5, 0.4),
            new SuggestionRules("topAlone", false, 0.1, 0.5, 0.4),
            new SuggestionRules("topAllAround", false, 0.3, 0.4, 0.3));

    private static final List<SuggestionRules> BUDGET_RULES = List.of(
            new SuggestionRules("cheapestTogether", true, 0.7, 0.2, 0.1),
            new SuggestionRules("bestVisibilityTogether", true, 0.4, 0.5, 0.1),
            new SuggestionRules("cheapestVisibilityAlone", false, 0.7, 0.2, 0.1));

    private static final Map<String, List<SuggestionRules>> RULES_MAP = Map.of(
            "premium", PREMIUM_RULES,
            "budget", BUDGET_RULES);

    public static List<Suggestion> suggest(
            String persona, int ticketNum, List<Seat> seatsList, Map<String, Integer> zonePrices) {
        List<String> reservedSeatIds = SessionState.getSelectedShowing().getReserved();
        List<Seat> availableSeats = seatsList.stream()
                .filter(seat -> !reservedSeatIds.contains(seat.getId()))
                .collect(Collectors.toList());

        List<Suggestion> suggestions = new ArrayList<>();

        for (SuggestionRules rules : RULES_MAP.get(persona)) {
            // Με 1 εισιτήριο το δίπλα-δίπλα δεν έχει νόημα
            if (ticketNum == 1 && rules.isTogetherOnly) continue;

            List<Seat> bestSeats = rules.isTogetherOnly
                    ? findBestTogether(availableSeats, ticketNum, rules, zonePrices)
                    : findBestAnywhere(availableSeats, ticketNum, rules, zonePrices);

            suggestions.add(new Suggestion(rules.name, bestSeats));
            availableSeats.removeAll(bestSeats);
        }

        return suggestions;
    }

    // απο 0 εως 1, η πιο φθηνη ζωνη παιρνει 1 και η πιο ακριβη 0
    public static double priceScore(Seat seat, Map<String, Integer> zonePrices) {
        int cheapest = Collections.min(zonePrices.values());
        int mostExpensive = Collections.max(zonePrices.values());
        int price = zonePrices.get(seat.getZone());

        return (mostExpensive == cheapest) ? 1.0 : (double) (mostExpensive - price) / (mostExpensive - cheapest);
    }

    public static int distanceScore(Seat seat) {
        double min = Double.MAX_VALUE;
        double max = 0;
        for (Seat s : Data.getSeats()) {
            if (s.getDistance() < min) min = s.getDistance();
            if (s.getDistance() > max) max = s.getDistance();
        }

        if (max == min) return 5;
        return (int) Math.round(5 - 4 * (seat.getDistance() - min) / (max - min));
    }

    private static double calculateScore(Seat seat, SuggestionRules rules, Map<String, Integer> zonePrices) {
        double priceScore = priceScore(seat, zonePrices);
        // λογω του πως είναι στο seats.yml το visibility και το comfort, τα μετασχηματιζουμε απο 1..5 -> 0..1
        double visibilityScore = (seat.getVisibility() - 1) / 4.0;
        double comfortScore = (seat.getComfort() - 1) / 4.0;

        return rules.priceWeight() * priceScore
                + rules.visibilityWeight() * visibilityScore
                + rules.comfortWeight() * comfortScore;
    }

    private static double groupScore(List<Seat> group, SuggestionRules rules, Map<String, Integer> zonePrices) {
        double total = 0;
        for (Seat seat : group) total += calculateScore(seat, rules, zonePrices);
        return total;
    }

    private static List<Seat> findBestAnywhere(
            List<Seat> availableSeats, int ticketNum, SuggestionRules rules, Map<String, Integer> zonePrices) {
        if (availableSeats.size() < ticketNum) return List.of();

        List<Seat> sortedByScore = new ArrayList<>(availableSeats);
        sortedByScore.sort(Comparator.comparingDouble((Seat seat) -> calculateScore(seat, rules, zonePrices))
                .reversed());

        List<Seat> bestSeats = new ArrayList<>(sortedByScore.subList(0, ticketNum));
        bestSeats.sort(Comparator.comparing(Seat::getId));
        return bestSeats;
    }

    // Bonus για τα τετράγωνα groups (πχ 2 μπροστά και 2 πίσω) για να τα προτιμάει απ'την ευθεία σειρά
    // (+0.1 σε κάθε θέση)
    private static final double BLOCK_BONUS_PER_SEAT = 0.1;

    public static boolean areSeatsTogether(List<Seat> seats) {
        return isStraightLine(seats) || isTwoRowBlock(seats);
    }

    private static boolean isStraightLine(List<Seat> seats) {
        List<Seat> sorted = sortedByRowAndNumber(seats);
        Seat first = sorted.get(0);
        Seat last = sorted.get(sorted.size() - 1);
        return sorted.stream().allMatch(seat -> seat.getRow().equals(first.getRow()))
                && last.getNumber() - first.getNumber() == sorted.size() - 1;
    }

    private static boolean isTwoRowBlock(List<Seat> seats) {
        int size = seats.size();
        if (size < 4 || size % 2 != 0) return false;

        List<Seat> sorted = sortedByRowAndNumber(seats);
        List<Seat> front = sorted.subList(0, size / 2);
        List<Seat> back = sorted.subList(size / 2, size);
        if (!isStraightLine(front) || !isStraightLine(back)) return false;

        char frontRow = front.get(0).getRow().charAt(0);
        char backRow = back.get(0).getRow().charAt(0);
        return backRow - frontRow == 1
                && front.get(0).getNumber() == back.get(0).getNumber();
    }

    public static List<Seat> sortedByRowAndNumber(List<Seat> seats) {
        List<Seat> sorted = new ArrayList<>(seats);
        sorted.sort(Comparator.comparing(Seat::getRow).thenComparingInt(Seat::getNumber));
        return sorted;
    }

    private static List<List<Seat>> getTogetherGroups(List<Seat> availableSeats, int ticketNum) {
        List<List<Seat>> groups = new ArrayList<>();

        Map<String, Seat> seatAt = new HashMap<>();
        for (Seat seat : availableSeats) seatAt.put(seat.getRow() + seat.getNumber(), seat);

        for (Seat start : availableSeats) {
            List<Seat> line = lineFrom(seatAt, start.getRow(), start.getNumber(), ticketNum);
            if (line != null) groups.add(line);
        }

        if (ticketNum >= 4 && ticketNum % 2 == 0) {
            for (Seat start : availableSeats) {
                String backRow = String.valueOf((char) (start.getRow().charAt(0) + 1));
                List<Seat> front = lineFrom(seatAt, start.getRow(), start.getNumber(), ticketNum / 2);
                List<Seat> back = lineFrom(seatAt, backRow, start.getNumber(), ticketNum / 2);
                if (front == null || back == null) continue;

                List<Seat> block = new ArrayList<>(front);
                block.addAll(back);
                groups.add(block);
            }
        }
        return groups;
    }

    private static List<Seat> lineFrom(Map<String, Seat> seatAt, String row, int number, int length) {
        List<Seat> line = new ArrayList<>(length);
        for (int i = 0; i < length; i++) {
            Seat seat = seatAt.get(row + (number + i));
            if (seat == null) return null;
            line.add(seat);
        }
        return line;
    }

    // Ο διάδρομος είναι ανάμεσα στην θέση 5 και την 6 (βλ. seats.yml)
    private static final int LAST_SEAT_BEFORE_AISLE = 5;

    private static boolean isSplitByAisle(List<Seat> group) {
        return group.stream().anyMatch(seat -> seat.getNumber() <= LAST_SEAT_BEFORE_AISLE)
                && group.stream().anyMatch(seat -> seat.getNumber() > LAST_SEAT_BEFORE_AISLE);
    }

    private static int groupPrice(List<Seat> group, Map<String, Integer> zonePrices) {
        return group.stream().mapToInt(seat -> zonePrices.get(seat.getZone())).sum();
    }

    private static List<Seat> findBestTogether(
            List<Seat> availableSeats, int ticketNum, SuggestionRules rules, Map<String, Integer> zonePrices) {
        List<Seat> bestGroup = List.of();
        double bestScore = -1;

        List<List<Seat>> groups = getTogetherGroups(availableSeats, ticketNum);
        // Οι τιμές στις οποίες υπάρχει group που δεν το χωρίζει ο διάδρομος
        Set<Integer> unsplitPrices = groups.stream()
                .filter(group -> !isSplitByAisle(group))
                .map(group -> groupPrice(group, zonePrices))
                .collect(Collectors.toSet());

        for (List<Seat> group : groups) {
            // Στην ίδια τιμή, το group που το χωρίζει ο διάδρομος απορρίπτεται ανεξάρτητα από το score
            if (isSplitByAisle(group) && unsplitPrices.contains(groupPrice(group, zonePrices))) continue;

            double score = groupScore(group, rules, zonePrices);
            if (isTwoRowBlock(group)) score += BLOCK_BONUS_PER_SEAT * group.size();
            if (score > bestScore) {
                bestScore = score;
                bestGroup = group;
            }
        }
        return bestGroup;
    }

    // Οι συνεχόμενες θέσεις της ίδιας σειράς μένουν μαζί πχ [E5, F2, F3] -> [[E5], [F2, F3]]
    public static List<List<Seat>> separateGroupedSeats(List<Seat> seats) {
        List<List<Seat>> runs = new ArrayList<>();
        List<Seat> currentRun = new ArrayList<>();

        for (Seat seat : SeatSuggester.sortedByRowAndNumber(seats)) {
            if (!currentRun.isEmpty()) {
                Seat previous = currentRun.get(currentRun.size() - 1);
                boolean continuesRun =
                        previous.getRow().equals(seat.getRow()) && seat.getNumber() == previous.getNumber() + 1;

                if (!continuesRun) {
                    runs.add(currentRun);
                    currentRun = new ArrayList<>();
                }
            }
            currentRun.add(seat);
        }
        if (!currentRun.isEmpty()) runs.add(currentRun);

        List<List<Seat>> merged = new ArrayList<>();
        for (List<Seat> run : runs) {
            if (!merged.isEmpty()) {
                List<Seat> previous = merged.get(merged.size() - 1);
                List<Seat> combined = new ArrayList<>(previous);
                combined.addAll(run);
                if (previous.size() == run.size() && SeatSuggester.areSeatsTogether(combined)) {
                    merged.set(merged.size() - 1, combined);
                    continue;
                }
            }
            merged.add(run);
        }
        return merged;
    }
}
