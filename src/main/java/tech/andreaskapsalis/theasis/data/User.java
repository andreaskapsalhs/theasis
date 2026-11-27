package tech.andreaskapsalis.theasis.data;

import java.util.List;
import lombok.Getter;
import lombok.Setter;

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
