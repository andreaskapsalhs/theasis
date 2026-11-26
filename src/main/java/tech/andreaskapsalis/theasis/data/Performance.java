package tech.andreaskapsalis.theasis.data;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

@Getter
@Setter
public class Performance {
    private String id;
    private String title;
    private String genre;
    private String venue;
    private String hall;
    private String duration;
    private String description;
    private int popularity;
    private Map<String, Integer> prices; // zone id -> price
    private List<Showing> showings;

    public int getTotalTicketsPrice(List<Seat> seats) {
        return seats.stream()
                .mapToInt(seat -> prices.get(seat.getZone()))
                .sum();
    }
}
