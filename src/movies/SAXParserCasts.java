package movies;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.*;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

import org.xml.sax.Attributes;
import org.xml.sax.SAXException;

import org.xml.sax.helpers.DefaultHandler;

public class SAXParserCasts extends DefaultHandler {

    Map<String, List<String>> casts;

    List<String> stars;

    private String tempVal;

    private String currentMovie;

    private int starsInMoviesCount;

    private int starsNotFound;

    List<Film> films;
    Map<String, String> actors;

    public SAXParserCasts(List<Film> films, Map<String, String> actors) {
        casts = new HashMap<>();
        this.films = films;
        this.actors = actors;
        starsInMoviesCount = 0;
        starsNotFound = 0;
    }

    public void runExample() {
        parseDocument();
        insertIntoDatabase();
        printData();
    }

    private void parseDocument() {

        //get a factory
        SAXParserFactory spf = SAXParserFactory.newInstance();
        try {

            //get a new instance of parser
            SAXParser sp = spf.newSAXParser();

            //parse the file and also register this class for call backs
            sp.parse("stanford-movies/casts124.xml", this);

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
            for (Film film : films) {
                if (casts.get(film.getId()) == null) {
                    continue;
                }
                for (String stagename : casts.get(film.getId())) {
                    if (actors.containsKey(stagename)) {
                        String checkQuery = "SELECT * FROM stars_in_movies WHERE starId = ? AND movieID = ?";
                        PreparedStatement checkStatement = conn.prepareStatement(checkQuery);
                        checkStatement.setString(1, actors.get(stagename));
                        checkStatement.setString(2, film.getId());
                        ResultSet rs = checkStatement.executeQuery();
                        if (rs.next()) {
                        } else {
                            String insertUpdate = "INSERT INTO stars_in_movies (starId, movieID) VALUES (?, ?)";
                            PreparedStatement insertUpdateStatement = conn.prepareStatement(insertUpdate);
                            insertUpdateStatement.setString(1, actors.get(stagename));
                            insertUpdateStatement.setString(2, film.getId());
                            starsInMoviesCount++;
                            insertUpdateStatement.executeUpdate();
                            insertUpdateStatement.close();
                        }
                        checkStatement.close();
                        rs.close();
                    } else {
                        starsNotFound++;
                    }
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

        System.out.println("Inserted " + starsInMoviesCount + " stars_in_movies");
        System.out.println(starsNotFound + " stars not found");

    }

    //Event Handlers
    public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
        //reset
        tempVal = "";
        if (qName.equalsIgnoreCase("filmc")) {
            stars = new ArrayList<>();
        }
    }

    public void characters(char[] ch, int start, int length) throws SAXException {
        tempVal = new String(ch, start, length);
    }
    public void endElement(String uri, String localName, String qName) throws SAXException {

        if (qName.equalsIgnoreCase("f")) {
            currentMovie = tempVal;
        } else if (qName.equalsIgnoreCase("a")) {
            if (tempVal.equals("") || tempVal.equals("s a")) {
                return;
            }
            stars.add(tempVal);
        } else if (qName.equalsIgnoreCase("filmc")) {
            if (stars.size() > 0) {
                casts.put(currentMovie, stars);
            }
        }
    }

}