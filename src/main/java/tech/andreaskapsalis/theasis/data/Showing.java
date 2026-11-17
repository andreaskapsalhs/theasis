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
}
