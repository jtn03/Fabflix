package movies;

import com.google.gson.JsonArray;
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
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;

@WebServlet(name = "movies.MetadataServlet", urlPatterns = "/api/_dashboard/metadata")
public class MetadataServlet extends HttpServlet {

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

        // Get a connection from dataSource and let resource manager close the connection after usage.
        try (Connection conn = dataSource.getConnection()) {

            DatabaseMetaData metaData = conn.getMetaData();
            String currentDatabase = conn.getCatalog();

            // Get all tables in the database
            ResultSet tablesRs = metaData.getTables(currentDatabase, null, "%", new String[]{"TABLE"});

            JsonArray tablesArray = new JsonArray();

            while (tablesRs.next()) {

                String tableName = tablesRs.getString("TABLE_NAME");
                JsonObject tableObject = new JsonObject();
                tableObject.addProperty("name", tableName);

                ResultSet columnsRs = metaData.getColumns(null, null, tableName, null);
                JsonArray columnsArray = new JsonArray();

                while (columnsRs.next()) {
                    String columnAttribute = columnsRs.getString("COLUMN_NAME");
                    String columnType = columnsRs.getString("TYPE_NAME");

                    JsonObject columnObject = new JsonObject();
                    columnObject.addProperty("attribute", columnAttribute);
                    columnObject.addProperty("type", columnType);

                    columnsArray.add(columnObject);
                }
                tableObject.add("columns", columnsArray);
                tablesArray.add(tableObject);
                columnsRs.close();
            }
            tablesRs.close();

            // Write JSON string to output
            out.write(tablesArray.toString());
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

    }

}
