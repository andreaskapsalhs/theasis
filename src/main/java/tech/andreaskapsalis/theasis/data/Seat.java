package tech.andreaskapsalis.theasis.data;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Seat {
    private String id;
    private String row;
    private int number;
    private String zone;
    private int visibility;
    private int comfort;
    private int access;
    private double distance;
    private boolean blocked;
}
