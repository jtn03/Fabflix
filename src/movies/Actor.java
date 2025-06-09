package movies;

import java.util.ArrayList;
import java.util.List;

public class Actor {
    private String id;
    private String name;
    private String birthyear;
    List<String> movieList;

    public Actor () {
        movieList = new ArrayList<String>();
        this.id = null;
        this.name = null;
        this.birthyear = null;
    }

    public Actor(String id, String name, String birthyear) {
        this.id = id;
        this.name = name;
        this.birthyear = birthyear;
    }

    public String getId() { return id; }

    public void setId(String id) { this.id = id; }

    public String getName() {
        return name;
    }

    public String getBirthYear() {  return birthyear; }

    public void setName(String name) { this.name = name; }

    public void setBirthYear(String birthyear) { this.birthyear = birthyear; }
}

