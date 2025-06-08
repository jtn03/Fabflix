package movies;

import java.util.ArrayList;
import java.util.List;

public class Film {
    private String id;
    private String title;
    private String year;
    private String director;
    List<String> genreList;

    public Film () {
        genreList = new ArrayList<>();
        this.id = null;
        this.title = null;
        this.year = null;
        this.director = null;
    }

    public Film(String id, String title, String year, String director) {
        this.id = id;
        this.title = title;
        this.year = year;
        this.director = director;
    }

    public String getId() { return id; }

    public void setId(String id) { this.id = id; }

    public String getTitle() {
        return title;
    }

    public String getYear() {  return year; }

    public String getDirector() {  return director; }

    public void addGenre(String genre) {  genreList.add(genre); }

    public List<String> getGenreList() { return genreList; }

    public void setTitle(String title) { this.title = title; }

    public void setYear(String year) { this.year = year; }

    public void setDirector(String director) { this.director = director; }
}

