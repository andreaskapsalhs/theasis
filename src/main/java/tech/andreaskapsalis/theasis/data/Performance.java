package tech.andreaskapsalis.theasis.data;

import java.util.List;
import java.util.Map;

public class Performance {
    public String id;
    public String title;
    public String genre;
    public String venue;
    public String hall;
    public String duration;
    public String description;
    public int popularity;
    public Map<String, Integer> prices; // zone id -> price
    public List<Showing> showings;
}
