package movies;

import java.io.IOException;
import java.sql.*;
import java.util.*;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

import org.xml.sax.Attributes;
import org.xml.sax.SAXException;

import org.xml.sax.helpers.DefaultHandler;

public class SAXParserMains extends DefaultHandler {

    private List<Film> myFilms;

    private String tempVal;

    private String currentDirector;

    //to maintain context
    private Film tempEmp;

    private int duplicateCount;
    private int inconsistentCount;
    private int movieCount;
    private int genreInMoviesCount;

    private Set<String> genres;
    private Map<String, Integer> genresMap;

    private List<Film> nonDuplicates;

    public SAXParserMains() {
        myFilms = new ArrayList<>();
        inconsistentCount = 0;
        duplicateCount = 0;
        movieCount = 0;
        genres = new HashSet<>();
        nonDuplicates = new ArrayList<>();
        genresMap = new HashMap<>();
        genreInMoviesCount = 0;
    }

    public void runExample() {
        parseDocument();
        insertGenres();
        insertIntoDatabase();
        insertGenresinMovies();
        printData();
    }

    private void parseDocument() {

        //get a factory
        SAXParserFactory spf = SAXParserFactory.newInstance();
        try {

            //get a new instance of parser
            SAXParser sp = spf.newSAXParser();

            //parse the file and also register this class for call backs
            sp.parse("stanford-movies/mains243.xml", this);

        } catch (SAXException se) {
            se.printStackTrace();
        } catch (ParserConfigurationException pce) {
            pce.printStackTrace();
        } catch (IOException ie) {
            ie.printStackTrace();
        }
    }

    private void insertIntoDatabase() {
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/moviedb", "mytestuser", "My6$Password")) {

            for (Film film : myFilms) {
                String checkQuery = "SELECT * FROM movies WHERE title = ? AND director = ? AND year = ?";
                PreparedStatement checkStatement = conn.prepareStatement(checkQuery);
                checkStatement.setString(1, film.getTitle());
                checkStatement.setString(2, film.getDirector());
                checkStatement.setInt(3, Integer.parseInt(film.getYear()));
                ResultSet rs = checkStatement.executeQuery();
                if (rs.next()) {
                    duplicateCount++;
                } else {
                    movieCount++;
                    nonDuplicates.add(film);
                    String insertUpdate = "INSERT INTO movies (id, title, director, year) VALUES (?, ?, ?, ?)";
                    PreparedStatement insertUpdateStatement = conn.prepareStatement(insertUpdate);
                    insertUpdateStatement.setString(1, film.getId());
                    insertUpdateStatement.setString(2, film.getTitle());
                    insertUpdateStatement.setString(3, film.getDirector());
                    insertUpdateStatement.setInt(4, Integer.parseInt(film.getYear()));

                    insertUpdateStatement.executeUpdate();
                    insertUpdateStatement.close();

                    String insertRating = "INSERT INTO ratings (movieId, rating, numVotes) VALUES (?, ?, ?)";
                    PreparedStatement insertRatingStatement = conn.prepareStatement(insertRating);
                    insertRatingStatement.setString(1, film.getId());
                    insertRatingStatement.setFloat(2, Float.parseFloat("0"));
                    insertRatingStatement.setInt(3, 1);

                    insertRatingStatement.executeUpdate();
                    insertRatingStatement.close();

                }
                checkStatement.close();
                rs.close();
            }

        } catch (Exception e) {
            // Write error message JSON object to output
            System.out.println(e.getMessage());
        }
    }

    private void insertGenres() {
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/moviedb", "mytestuser", "My6$Password")) {

            String idCheck = "SELECT * FROM genres";
            PreparedStatement idCheckStatement = conn.prepareStatement(idCheck);
            ResultSet idCheckrs = idCheckStatement.executeQuery();
            int currentid = 0;
            while (idCheckrs.next()) {
                currentid = Integer.parseInt(idCheckrs.getString("id"));
                genresMap.put(idCheckrs.getString("name").toLowerCase(), currentid);
            }
            currentid++;
            idCheckStatement.close();
            idCheckrs.close();


            for (String genre : genres) {
                String checkQuery = "SELECT * FROM genres WHERE name = ?";
                PreparedStatement checkStatement = conn.prepareStatement(checkQuery);
                checkStatement.setString(1, genre);
                ResultSet rs = checkStatement.executeQuery();
                if (rs.next()) {
                } else {
                    String insertUpdate = "INSERT INTO genres (name) VALUES (?)";
                    PreparedStatement insertUpdateStatement = conn.prepareStatement(insertUpdate);
                    insertUpdateStatement.setString(1, genre);
                    insertUpdateStatement.executeUpdate();
                    insertUpdateStatement.close();
                    genresMap.put(genre.toLowerCase(), currentid);
                    currentid++;
                }
                checkStatement.close();
                rs.close();
            }
        } catch (Exception e) {
            // Write error message JSON object to output
            System.out.println(e.getMessage());
        }
    }

    private void insertGenresinMovies() {
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/moviedb", "mytestuser", "My6$Password")) {
            for (Film film : nonDuplicates) {
                for (String genre : film.getGenreList()) {
                    String checkQuery = "SELECT * FROM genres_in_movies WHERE genreID = ? AND movieID = ?";
                    PreparedStatement checkStatement = conn.prepareStatement(checkQuery);
                    checkStatement.setInt(1, genresMap.get(genre.toLowerCase()));
                    checkStatement.setString(2, film.getId());
                    ResultSet rs = checkStatement.executeQuery();
                    if (rs.next()) {
                    } else {
                        String insertUpdate = "INSERT INTO genres_in_movies (genreID, movieID) VALUES (?, ?)";
                        PreparedStatement insertUpdateStatement = conn.prepareStatement(insertUpdate);
                        insertUpdateStatement.setInt(1, genresMap.get(genre.toLowerCase()));
                        insertUpdateStatement.setString(2, film.getId());
                        genreInMoviesCount++;
                        insertUpdateStatement.executeUpdate();
                        insertUpdateStatement.close();
                    }
                    checkStatement.close();
                    rs.close();
                }
            }
        } catch (Exception e) {
            // Write error message JSON object to output
            System.out.println(e.getMessage());
        }
    }

    /**
     * Iterate through the list and print
     * the contents
     */
    private void printData() {

        System.out.println("Inserted " + movieCount + " movies");
        System.out.println(duplicateCount + " duplicate movies");
        System.out.println(inconsistentCount + " inconsistent movies");
        System.out.println("Inserted " + genres.size() + " genres");
        System.out.println("Inserted " + genreInMoviesCount + " genres_in_movies");
    }

    //Event Handlers
    public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
        //reset
        tempVal = "";
        if (qName.equalsIgnoreCase("film")) {
            //create a new instance of employee
            tempEmp = new Film();
            tempEmp.setDirector(currentDirector);
        }
    }

    public void characters(char[] ch, int start, int length) throws SAXException {
        tempVal = new String(ch, start, length);
    }

    public void endElement(String uri, String localName, String qName) throws SAXException {

        if (qName.equalsIgnoreCase("film")) {
            //add it to the list
            if (tempEmp.getId() == null || tempEmp.getId().isEmpty()) {
                inconsistentCount++;
            }
            else if (tempEmp.getTitle() == null || tempEmp.getTitle().isEmpty()) {
                inconsistentCount++;
            }
            else if (tempEmp.getTitle().equals("NKT")) {
                inconsistentCount++;
            }
            else if (tempEmp.getDirector() == null || tempEmp.getDirector().isEmpty()) {
                inconsistentCount++;
            }
            else if (tempEmp.getDirector().contains("Un")) {
                inconsistentCount++;
            }
            else if (tempEmp.getYear() == null || tempEmp.getYear().isEmpty()) {
                inconsistentCount++;
            }
            else if (tempEmp.getGenreList().size() < 1) {
                inconsistentCount++;
            }
            else {
                for (Film film : myFilms) {
                    if (tempEmp.getId().equals(film.getId())) {
                        duplicateCount++;
                        return;
                    }
                    if (tempEmp.getTitle().equals(film.getTitle())) {
                        if (tempEmp.getDirector().equals(film.getDirector())) {
                            if (tempEmp.getYear().equals(film.getYear())) {
                                duplicateCount++;
                                return;
                            }
                        }
                    }
                }
                myFilms.add(tempEmp);
            }
        } else if (qName.equalsIgnoreCase("dirname")) {
            currentDirector = tempVal;
        } else if (qName.equalsIgnoreCase("cat")) {
            if (!tempVal.isEmpty()) {
                tempEmp.addGenre(tempVal);
                genres.add(tempVal);
            }
        } else if (qName.equalsIgnoreCase("fid")) {
            tempEmp.setId(tempVal);
        } else if (qName.equalsIgnoreCase("t")) {
            tempEmp.setTitle(tempVal);
        } else if (qName.equalsIgnoreCase("year")) {
            try {
                tempEmp.setYear(tempVal);
                Integer.parseInt(tempVal);
            } catch (NumberFormatException nfe) {
                tempEmp.setYear(null);
            }
        }

    }

    public List<Film> getMyFilms() {
        return nonDuplicates;
    }

    public static void main(String[] args) {
        SAXParserMains spe = new SAXParserMains();
        spe.runExample();
    }

}
