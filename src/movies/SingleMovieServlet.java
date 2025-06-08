package movies;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import javax.sql.DataSource;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

// Declaring a WebServlet called movies.SingleStarServlet, which maps to url "/api/single-star"
@WebServlet(name = "movies.SingleMovieServlet", urlPatterns = "/api/single-movie")
public class SingleMovieServlet extends HttpServlet {
    private static final long serialVersionUID = 2L;

    // Create a dataSource which registered in web.xml
    private DataSource dataSource;

    public void init(ServletConfig config) {
        try {
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/moviedb");
        } catch (NamingException e) {
            e.printStackTrace();
        }
    }

    /**
     * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse
     * response)
     */
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {

        response.setContentType("application/json"); // Response mime type

        // Retrieve parameter id from url request.
        String id = request.getParameter("id");

        // The log message can be found in localhost log
        request.getServletContext().log("getting id: " + id);

        // Output stream to STDOUT
        PrintWriter out = response.getWriter();

        // Get a connection from dataSource and let resource manager close the connection after usage.
        try (Connection conn = dataSource.getConnection()) {
            // Get a connection from dataSource

            // Construct a query with parameter represented by "?"
            String movieQuery = "SELECT m.*, r.rating " +
                    "FROM movies m, ratings r " +
                    "WHERE m.id = ? AND m.id = r.movieId";

            // Declare our statement
            PreparedStatement movieStatement = conn.prepareStatement(movieQuery);

            // Set the parameter represented by "?" in the query to the id we get from url,
            // num 1 indicates the first "?" in the query
            movieStatement.setString(1, id);

            // Perform the query
            ResultSet movieRs = movieStatement.executeQuery();

            JsonArray jsonArray = new JsonArray();

            // Iterate through each row of rs
            while (movieRs.next()) {

                // Get movie info
                String movieId = movieRs.getString("id");
                String movieTitle = movieRs.getString("title");
                String movieYear = movieRs.getString("year");
                String movieDirector = movieRs.getString("director");
                String movieRating = movieRs.getString("rating");

                // Create a JsonObject based on the data we retrieve from movieRs
                JsonObject jsonObject = new JsonObject();
                jsonObject.addProperty("movie_id", movieId);
                jsonObject.addProperty("movie_title", movieTitle);
                jsonObject.addProperty("movie_year", movieYear);
                jsonObject.addProperty("movie_director", movieDirector);
                jsonObject.addProperty("movie_rating", movieRating);


                // Get all genres
                String genresQuery = "SELECT g.id, g.name " +
                        "FROM genres g, genres_in_movies gim " +
                        "WHERE g.id=gim.genreId " +
                        "AND gim.movieId=? " +
                        "ORDER BY g.name"; // Alphabetical order
                PreparedStatement genresStatement = conn.prepareStatement(genresQuery);
                genresStatement.setString(1, movieId);
                ResultSet genresRs = genresStatement.executeQuery();

                JsonArray genresArray = new JsonArray();
                while (genresRs.next()) {
                    String genreId = genresRs.getString("id");
                    String genreName = genresRs.getString("name");

                    JsonObject genreJsonObject = new JsonObject();
                    genreJsonObject.addProperty("genre_id", genreId);
                    genreJsonObject.addProperty("genre_name", genreName);
                    genresArray.add(genreJsonObject);
                }
                genresRs.close();
                genresStatement.close();
                jsonObject.add("genres", genresArray);

                // Get all stars
                String starsQuery = "SELECT s.id, s.name " +
                        "FROM stars s, stars_in_movies sim, stars_in_movies sim2 " +
                        "WHERE s.id=sim.starId AND sim.movieId=? " +
                        "AND s.id=sim2.starId " +
                        "GROUP BY s.id, s.name " +
                        "ORDER BY COUNT(sim2.movieId) DESC, s.name ASC"; // Order by movie played, then alphabetical
                PreparedStatement starsStatement = conn.prepareStatement(starsQuery);
                starsStatement.setString(1, movieId);
                ResultSet starsRs = starsStatement.executeQuery();

                JsonArray starsArray = new JsonArray();
                while (starsRs.next()) {
                    JsonObject starsJsonObject = new JsonObject();
                    String starId = starsRs.getString("id");
                    String starName = starsRs.getString("name");

                    starsJsonObject.addProperty("star_id", starId);
                    starsJsonObject.addProperty("star_name", starName);
                    starsArray.add(starsJsonObject);
                }
                starsRs.close();
                starsStatement.close();
                jsonObject.add("stars", starsArray);

                jsonArray.add(jsonObject);
            }
            movieRs.close();
            movieStatement.close();

            // Write JSON string to output
            out.write(jsonArray.toString());
            // Set response status to 200 (OK)
            response.setStatus(200);

        } catch (Exception e) {
            // Write error message JSON object to output
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("errorMessage", e.getMessage());
            out.write(jsonObject.toString());

            // Log error to localhost log
            request.getServletContext().log("Error:", e);
            // Set response status to 500 (Internal Server Error)
            response.setStatus(500);
        } finally {
            out.close();
        }

        // Always remember to close db connection after usage. Here it's done by try-with-resources

    }

}
