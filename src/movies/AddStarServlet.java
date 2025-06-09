package movies;

import com.google.gson.JsonObject;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.sql.Types;


@WebServlet(name = "movies.AddStarServlet", urlPatterns = "/api/_dashboard/star")
public class AddStarServlet extends HttpServlet {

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
        String starName = request.getParameter("star_name");
        String birthYear = request.getParameter("birth_year");

        // Get a connection from dataSource and let resource manager close the connection after usage.
        try (Connection conn = dataSource.getConnection()) {

            // Make stored procedure call
            CallableStatement statement = conn.prepareCall("{call add_star(?,?)}");
            statement.setString(1, starName);

            if (birthYear != null) {
                statement.setInt(2, Integer.parseInt(birthYear));
            } else {
                statement.setNull(2, Types.INTEGER);
            }

            statement.execute();
            ResultSet newIdRs = statement.getResultSet();
            if (newIdRs.next()) {
                String newId = newIdRs.getString("new_id");
                responseJsonObject.addProperty("new_id", newId);
                responseJsonObject.addProperty("status", "success");
                responseJsonObject.addProperty("message", "success");
            }

            newIdRs.close();
            statement.close();

            out.write(responseJsonObject.toString());
            response.setStatus(200);
        } catch (Exception e) {
            // Write error message JSON object to output
            responseJsonObject.addProperty("errorMessage", e.getMessage());
            out.write(responseJsonObject.toString());

            // Set response status to 500 (Internal Server Error)
            response.setStatus(500);
        } finally {
            out.close();
        }
    }
}
