package tech.andreaskapsalis.theasis.data;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class User {
    private String email;
    private String password;
    private String name;
    private String logoFileName;
    private String persona; // budget | premium
    private String phone;
    private List<String> favGenres;
}
