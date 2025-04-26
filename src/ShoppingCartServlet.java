import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@WebServlet(name = "ShoppingCartServlet", urlPatterns = "/api/shopping-cart")
public class ShoppingCartServlet extends HttpServlet {
    private static final long serialVersionUID = 2L;

    private DataSource dataSource;

    public void init(ServletConfig config) {
        try {
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/moviedb");
        } catch (NamingException e) {
            e.printStackTrace();
        }
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // Retrieve cart from session
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();
        HttpSession session = request.getSession();
        ShoppingCart cart = (ShoppingCart) session.getAttribute("cart");
        if (cart == null) {
            cart = new ShoppingCart();
            session.setAttribute("cart", cart);
        }

        JsonArray jsonArray = new JsonArray();
        // Convert cart items to JSON
        for (int i=0; i < cart.getCount(); i++) {
            Movie movie = cart.getMovie(i);
            String movieId = movie.getId();
            String movieTitle = movie.getTitle();
            int moviePrice = movie.getPrice();
            int movieQuantity = movie.getQuantity();

            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("movie_id", movieId);
            jsonObject.addProperty("movie_title", movieTitle);
            jsonObject.addProperty("movie_price", moviePrice);
            jsonObject.addProperty("movie_quantity", movieQuantity);

            jsonArray.add(jsonObject);
        }

        out.write(jsonArray.toString());
        response.setStatus(200);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {

        String action = request.getParameter("action");
        String movieId = request.getParameter("movieId");
        int movieQuantity = Integer.valueOf(request.getParameter("movieQuantity"));


        PrintWriter out = response.getWriter();

        HttpSession session = request.getSession();
        ShoppingCart cart = (ShoppingCart) session.getAttribute("cart");
        if (cart == null) {
            cart = new ShoppingCart();
            session.setAttribute("cart", cart);
        }

        switch (action) {
            case "add":

                if (cart.getMoviebyID(movieId) != null) {
                    cart.getMoviebyID(movieId).modifyQuantity(1);
                    break;
                }

                try (Connection conn = dataSource.getConnection()) {
                    String query = "SELECT m.title FROM movies as m WHERE m.id = ? ";
                    PreparedStatement statement = conn.prepareStatement(query);
                    statement.setString(1, movieId);
                    ResultSet rs = statement.executeQuery();
                    rs.next();
                    String movieTitle = rs.getString("title");


                    cart.addMovie(new Movie(movieId, movieTitle, 1, (int)(Math.random() * (50 - 20 + 1)) + 20));


                    rs.close();
                    statement.close();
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
                break;

            case "update":
                if (movieQuantity < 0 && cart.getMoviebyID(movieId).getQuantity() < 2) {
                    cart.removeMovie(movieId);
                }
                cart.getMoviebyID(movieId).modifyQuantity(movieQuantity);
                break;

            case "remove":
                cart.removeMovie(movieId);
                break;

            default:
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        }

        System.out.println("action " + action);
        if (action.equals("update") || action.equals("remove")) {

            response.setContentType("application/json");
            JsonArray jsonArray = new JsonArray();
            // Convert cart items to JSON

            for (int i=0; i < cart.getCount(); i++) {
                Movie movie = cart.getMovie(i);
                movieId = movie.getId();
                String movieTitle = movie.getTitle();
                int moviePrice = movie.getPrice();
                movieQuantity = movie.getQuantity();

                JsonObject jsonObject = new JsonObject();
                jsonObject.addProperty("movie_id", movieId);
                jsonObject.addProperty("movie_title", movieTitle);
                jsonObject.addProperty("movie_price", moviePrice);
                jsonObject.addProperty("movie_quantity", movieQuantity);

                jsonArray.add(jsonObject);
            }

            out.write(jsonArray.toString());
        }
        response.setStatus(200);
    }
}