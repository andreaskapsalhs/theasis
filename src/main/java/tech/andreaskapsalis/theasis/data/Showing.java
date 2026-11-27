package tech.andreaskapsalis.theasis.data;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class Showing {
    private String id;
    private String date;
    private String time;
    private List<String> reserved;

    // κάνει reserve τις θέσεις για αυτή την παράσταση (μόνο στη μνήμη (!), δεν σώζεται στο yml)
    public void reserve(List<Seat> seats) {
        for (Seat seat : seats) reserved.add(seat.getId());
    }
}
