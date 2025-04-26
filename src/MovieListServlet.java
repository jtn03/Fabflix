import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;


// Declaring a WebServlet called MovieListServlet, which maps to url "/api/movielist"
@WebServlet(name = "MovieListServlet", urlPatterns = "/api/movielist")
public class MovieListServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // Create a dataSource which registered in web.
    private DataSource dataSource;

    public void init(ServletConfig config) {
        try {
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/moviedb");
        } catch (NamingException e) {
            e.printStackTrace();
        }
    }

    /**
     * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
     */
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {

        response.setContentType("application/json"); // Response mime type
        // Output stream to STDOUT
        PrintWriter out = response.getWriter();

        // Restore from session
        HttpSession session = request.getSession();
        if ("true".equals(request.getParameter("restore"))) {
            String cachedData = (String) session.getAttribute("lastMovieList");
            if (cachedData != null) {
                out.write(cachedData);
                response.setStatus(200);
                out.close();
                return;
            }
        }

        // Get parameters from AJAX
        String title = request.getParameter("title");
        String year = request.getParameter("year");
        String director = request.getParameter("director");
        String star = request.getParameter("star");
        String genre = request.getParameter("genre");
        String prefix = request.getParameter("prefix");


        // Get a connection from dataSource and let resource manager close the connection after usage.
        try (Connection conn = dataSource.getConnection()) {

            // Declare our statement
            // Statement moviesStatement = conn.createStatement();
            String moviesQuery = "SELECT m.*, r.rating," +
                        "GROUP_CONCAT(DISTINCT g.name SEPARATOR ', ') AS genres, " +
                        "GROUP_CONCAT(DISTINCT CONCAT(s.id, ':', s.name) SEPARATOR ', ') AS stars " +
                        "FROM movies AS m " +
                        "JOIN ratings AS r ON m.id = r.movieId " +
                        "JOIN genres_in_movies AS gim ON m.id = gim.movieID " +
                        "JOIN genres AS g ON gim.genreID = g.id " +
                        "JOIN stars_in_movies AS sim ON m.id = sim.movieID " +
                        "JOIN stars AS s ON sim.starId = s.id " +
                        "WHERE 1=1 ";

            List<String> conditions = new ArrayList<>();
            List<String> parameters = new ArrayList<>();

            if (title != null && !title.trim().isEmpty()) {
                conditions.add("AND m.title LIKE ?");
                parameters.add("%" + title.trim() + "%");
            }
            if (year != null && !year.trim().isEmpty()) {
                conditions.add("AND m.year = ?");
                parameters.add(year.trim());
            }
            if (director != null && !director.trim().isEmpty()) {
                conditions.add("AND m.director LIKE ?");
                parameters.add("%" + director.trim() + "%");
            }
            if (star != null && !star.trim().isEmpty()) {
                conditions.add("AND s.name LIKE ?");
                parameters.add("%" + star.trim() + "%");
            }

            if (genre != null && !genre.trim().isEmpty()) {
                conditions.add("AND g.id = ?");
                parameters.add(genre.trim());
            }

            if (prefix != null && !prefix.trim().isEmpty()) {
                if (prefix.equals("*")) {
                    conditions.add("AND m.title REGEXP '^[^a-zA-Z0-9]'");
                }
                else {
                    conditions.add("AND m.title LIKE ?");
                    parameters.add(prefix.trim() + "%");
                }
            }

            moviesQuery = moviesQuery + String.join(" ", conditions) + "GROUP BY m.id";

            PreparedStatement moviesStatement = conn.prepareStatement(moviesQuery);
            for (int i=0; i < parameters.size(); i++) {
                moviesStatement.setString(i + 1, parameters.get(i));
            }

            // Perform the query
            ResultSet moviesRs = moviesStatement.executeQuery();

            JsonArray jsonArray = new JsonArray();

            // Iterate through each row of rs (each movie)
            while (moviesRs.next()) {
                // Start with getting data from moviesRs
                String movie_id = moviesRs.getString("id");
                String movie_title = moviesRs.getString("title");
                String movie_year = moviesRs.getString("year");
                String movie_director = moviesRs.getString("director");
                String rating = moviesRs.getString("rating");

                // Create a JsonObject based on the data we retrieve from moviesRs
                JsonObject jsonObject = new JsonObject();
                jsonObject.addProperty("movie_id", movie_id);
                jsonObject.addProperty("movie_title", movie_title);
                jsonObject.addProperty("movie_year", movie_year);
                jsonObject.addProperty("movie_director", movie_director);
                jsonObject.addProperty("rating", rating);

                // Get first 3 genres
                String genresQuery = "SELECT g.id, g.name " +
                        "FROM genres g, genres_in_movies gim " +
                        "WHERE g.id=gim.genreId " +
                        "AND gim.movieId=? " +
                        "LIMIT 3";
                PreparedStatement genresStatement = conn.prepareStatement(genresQuery);
                genresStatement.setString(1, movie_id);
                ResultSet genresRs = genresStatement.executeQuery();

                JsonArray genresArray = new JsonArray();
                while (genresRs.next()) {
                    String genre_id = genresRs.getString("id");
                    String genre_name = genresRs.getString("name");

                    JsonObject genreJsonObject = new JsonObject();
                    genreJsonObject.addProperty("genre_id", genre_id);
                    genreJsonObject.addProperty("genre_name", genre_name);
                    genresArray.add(genreJsonObject);
                }
                genresRs.close();
                genresStatement.close();
                jsonObject.add("first3_genres", genresArray);

                // Get first 3 stars
                String starsQuery = "SELECT s.id, s.name " +
                        "FROM stars s, stars_in_movies sim " +
                        "WHERE s.id=sim.starId " +
                        "AND sim.movieId=? " +
                        "LIMIT 3";
                PreparedStatement starsStatement = conn.prepareStatement(starsQuery);
                starsStatement.setString(1, movie_id);
                ResultSet starsRs = starsStatement.executeQuery();

                JsonArray starsArray = new JsonArray();
                while (starsRs.next()) {
                    JsonObject starsJsonObject = new JsonObject();
                    String star_id = starsRs.getString("id");
                    String star_name = starsRs.getString("name");

                    starsJsonObject.addProperty("star_id", star_id);
                    starsJsonObject.addProperty("star_name", star_name);
                    starsArray.add(starsJsonObject);
                }
                starsRs.close();
                starsStatement.close();
                jsonObject.add("first3_stars", starsArray);

                jsonArray.add(jsonObject);
            }
            moviesRs.close();
            moviesStatement.close();

            // Set session
            session.setAttribute("lastMovieList", jsonArray.toString());

            // Log to localhost log
            request.getServletContext().log("getting " + jsonArray.size() + " results");

            // Write JSON string to output
            out.write(jsonArray.toString());
            // Set response status to 200 (OK)
            response.setStatus(200);

        } catch (Exception e) {

            // Write error message JSON object to output
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("errorMessage", e.getMessage());
            out.write(jsonObject.toString());

            // Set response status to 500 (Internal Server Error)
            response.setStatus(500);
        } finally {
            out.close();
        }

        // Always remember to close db connection after usage. Here it's done by try-with-resources

    }
}