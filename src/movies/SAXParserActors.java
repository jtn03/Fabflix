package movies;

import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.sql.Connection;
import java.util.Map;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

import org.xml.sax.Attributes;
import org.xml.sax.SAXException;

import org.xml.sax.helpers.DefaultHandler;

public class SAXParserActors extends DefaultHandler {

    List<Actor> myActors;

    Map<String, String> noDuplicates;

    int duplicateCount;

    int actorCount;

    private String tempVal;

    //to maintain context
    private Actor tempEmp;

    List<Actor> insertList;

    public SAXParserActors() {
        myActors = new ArrayList<>();
        duplicateCount = 0;
        actorCount = 0;
        noDuplicates = new HashMap<>();
        insertList = new ArrayList<>();
    }

    public void runExample() {
        parseDocument();
        checkDuplicatesSQL();
        printData();
    }

    private void parseDocument() {

        //get a factory
        SAXParserFactory spf = SAXParserFactory.newInstance();
        try {

            //get a new instance of parser
            SAXParser sp = spf.newSAXParser();

            //parse the file and also register this class for call backs
            sp.parse("stanford-movies/actors63.xml", this);

        } catch (SAXException se) {
            se.printStackTrace();
        } catch (ParserConfigurationException pce) {
            pce.printStackTrace();
        } catch (IOException ie) {
            ie.printStackTrace();
        }
    }

    /**
     * Iterate through the list and print
     * the contents
     */
    private void printData() {

        System.out.println("Inserted " + actorCount + " stars");
        System.out.println(duplicateCount + " duplicate stars");
    }

    private void checkDuplicatesSQL() {
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/moviedb", "mytestuser", "My6$Password")) {

            String idCheck = "SELECT MAX(id) AS max_id FROM stars";
            PreparedStatement idCheckStatement = conn.prepareStatement(idCheck);
            ResultSet idCheckrs = idCheckStatement.executeQuery();
            String currentid = "";
            if (idCheckrs.next()) {
                currentid = idCheckrs.getString("max_id");
            }
            currentid = currentid.substring(2);
            int tempcurrentid = 0;
            try {
                tempcurrentid = Integer.parseInt(currentid) + 1;
            } catch (NumberFormatException e) {
                System.out.println("ID WENT WRONG");
            }
            currentid = "nm" + Integer.toString(tempcurrentid);
            idCheckStatement.close();
            idCheckrs.close();

            for (Actor actor : myActors) {
                String checkQuery = "SELECT * FROM stars WHERE name = ?";
                PreparedStatement checkStatement = conn.prepareStatement(checkQuery);
                checkStatement.setString(1, actor.getName());
                ResultSet rs = checkStatement.executeQuery();
                if (rs.next()) {
                    duplicateCount++;
                } else {
                    actorCount++;
                    insertList.add(actor);
                }
                checkStatement.close();
                rs.close();
            }

            int i=1;
            String insertUpdate = "INSERT INTO stars (id, name, birthYear) VALUES (?, ?, ?)";
            PreparedStatement insertUpdateStatement = conn.prepareStatement(insertUpdate);
            for (Actor actor: insertList) {
                insertUpdateStatement.setString(1, currentid);
                insertUpdateStatement.setString(2, actor.getName());
                if (actor.getBirthYear() == null) {
                    insertUpdateStatement.setNull(3, Types.INTEGER);
                } else {
                    insertUpdateStatement.setInt(3, Integer.parseInt(actor.getBirthYear()));
                }
                insertUpdateStatement.addBatch();

                noDuplicates.put(actor.getName(), currentid);
                tempcurrentid++;
                currentid = "nm" + Integer.toString(tempcurrentid);

                if (i % 1000 == 0) {
                    insertUpdateStatement.executeBatch();
                    insertUpdateStatement.clearBatch();
                }
                i++;
            }
            insertUpdateStatement.executeBatch();
            insertUpdateStatement.close();

        } catch (Exception e) {
            // Write error message JSON object to output
            System.out.println(e.getMessage());
        }
    }

    //Event Handlers
    public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
        //reset
        tempVal = "";
        if (qName.equalsIgnoreCase("actor")) {
            //create a new instance of employee
            tempEmp = new Actor();
        }
    }

    public void characters(char[] ch, int start, int length) throws SAXException {
        tempVal = new String(ch, start, length);
    }
    public void endElement(String uri, String localName, String qName) throws SAXException {

        if (qName.equalsIgnoreCase("actor")) {
            for (Actor actor : myActors) {
                if (actor.getName().equals(tempEmp.getName())) {
                    duplicateCount++;
                    return;
                }
            }
            if (tempEmp.getName() == null || tempEmp.getName().equals("")) {
                duplicateCount++;
                return;
            }
            myActors.add(tempEmp);
        } else if (qName.equalsIgnoreCase("stagename")) {
            tempEmp.setName(tempVal);
        } else if (qName.equalsIgnoreCase("dob")) {
            try {
                tempEmp.setBirthYear(tempVal);
                Integer.parseInt(tempVal);
            } catch (NumberFormatException nfe) {
                tempEmp.setBirthYear(null);
            }
        }
    }

    public Map<String, String> getMyActors() {
        return noDuplicates;
    }

    public static void main(String[] args) {
        SAXParserActors spe = new SAXParserActors();
        spe.runExample();
    }

}