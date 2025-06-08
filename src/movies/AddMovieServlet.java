package movies;

import com.google.gson.JsonObject;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Types;


@WebServlet(name = "movies.AddMovieServlet", urlPatterns = "/api/_dashboard/movie")
public class AddMovieServlet extends HttpServlet {

    // Create a dataSource which registered in web.
    private DataSource dataSource;

    public void init(ServletConfig config) {
        try {
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/writeDB");
        } catch (NamingException e) {
            e.printStackTrace();
        }
    }

    /**
     * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
     */
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {

        // Output stream to STDOUT
        PrintWriter out = response.getWriter();
        JsonObject responseJsonObject = new JsonObject();

        // Get parameters
        String movieTitle = request.getParameter("movie_title");
        String movieYear = request.getParameter("movie_year");
        String director = request.getParameter("director");
        String starName = request.getParameter("star_name");
        String birthYear = request.getParameter("birth_year");
        String genre = request.getParameter("genre");

        // Get a connection from dataSource and let resource manager close the connection after usage.
        try (Connection conn = dataSource.getConnection()) {

            // Make stored procedure call
            CallableStatement statement = conn.prepareCall("{call add_movie(?,?,?,?,?,?,?)}");
            statement.setString(1, movieTitle);
            statement.setInt(2, Integer.parseInt(movieYear));
            statement.setString(3, director);
            statement.setString(4, starName);

            if (birthYear != null && !birthYear.isEmpty()) {
                statement.setInt(5, Integer.parseInt(birthYear));
            } else {
                statement.setNull(5, Types.INTEGER);
            }
            statement.setString(6, genre);

            // Register output parameter
            statement.registerOutParameter(7, Types.VARCHAR); // status

            // Execute the procedure and check for result set
            boolean hasResults = statement.execute();

            // Get output status
            String status = statement.getString(7);

            if ("ERROR".equals(status)) {
                throw new RuntimeException("Database error during movie insertion");
            }

            if ("DUPLICATE".equals(status)) {
                responseJsonObject.addProperty("status", "duplicate");
                responseJsonObject.addProperty("message", "Error! Duplicate movie");
                statement.close();
                out.write(responseJsonObject.toString());
                return;
            }

            // Get result set
            ResultSet newMovieRs = null;

            if (hasResults) {
                newMovieRs = statement.getResultSet();
            } else if (statement.getMoreResults()) {
                newMovieRs = statement.getResultSet();
            }

            // Process results
            if (newMovieRs != null && newMovieRs.next()) {
                String newMovieId = newMovieRs.getString("new_movieId");
                String newStarId = newMovieRs.getString("new_starId");
                String newGenreId = newMovieRs.getString("new_genreId");

                responseJsonObject.addProperty("new_movieId", newMovieId);
                responseJsonObject.addProperty("new_starId", newStarId);
                responseJsonObject.addProperty("new_genreId", newGenreId);
                responseJsonObject.addProperty("status", "success");
                responseJsonObject.addProperty("message", "movies.Movie inserted successfully");

                newMovieRs.close();
            }

            statement.close();
            out.write(responseJsonObject.toString());
            response.setStatus(200);

        } catch (Exception e) {
            // Write error message JSON object to output
            responseJsonObject.addProperty("status", "error");
            responseJsonObject.addProperty("message", e.getMessage());
            out.write(responseJsonObject.toString());

            // Set response status to 500 (Internal Server Error)
            response.setStatus(500);
        } finally {
            out.close();
        }
    }
}