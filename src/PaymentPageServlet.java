import com.google.gson.JsonObject;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;

@WebServlet(name = "PaymentPageServlet", urlPatterns = "/api/payment-page")
public class PaymentPageServlet extends HttpServlet {

    // Create a dataSource which registered in web.
    private DataSource dataSource;

    public void init(ServletConfig config) {
        try {
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/MySQLReadWrite");
        } catch (NamingException e) {
            e.printStackTrace();
        }
    }

    /**
     * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
     */
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        PrintWriter out = response.getWriter();
        JsonObject jsonObject = new JsonObject();
        HttpSession session = request.getSession();
        ShoppingCart cart = (ShoppingCart) session.getAttribute("cart");
        if (cart == null) {
            cart = new ShoppingCart();
            session.setAttribute("cart", cart);
        }
        jsonObject.addProperty("total_price", cart.getTotalPrice());
        out.write(jsonObject.toString());
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // Output stream to STDOUT
        PrintWriter out = response.getWriter();

        String firstname = request.getParameter("firstname");
        String lastname = request.getParameter("lastname");
        String creditcardnumber = request.getParameter("creditcardnumber");
        String expirationdate = request.getParameter("expirationdate");

        JsonObject responseJsonObject = new JsonObject();

        // Get a connection from dataSource and let resource manager close the connection after usage.
        try (Connection conn = dataSource.getConnection()) {

            // Check if username and password in database
            String checkoutQuery = "SELECT customers.id, creditcards.firstName, creditcards.lastName, customers.ccId, creditcards.expiration " +
                "FROM customers JOIN creditcards ON customers.ccId = creditcards.id " +
                "WHERE creditcards.firstName = ? AND creditcards.lastName = ? AND creditcards.id = ? AND creditcards.expiration = ?";
            PreparedStatement checkoutStatement = conn.prepareStatement(checkoutQuery);
            checkoutStatement.setString(1, firstname);
            checkoutStatement.setString(2, lastname);
            checkoutStatement.setString(3, creditcardnumber);
            checkoutStatement.setString(4, expirationdate);

            ResultSet checkoutRs = checkoutStatement.executeQuery();
            if (checkoutRs.next()) {
                HttpSession session = request.getSession();
                ShoppingCart cart = (ShoppingCart) session.getAttribute("cart");

                for (int i=0; i<cart.getCount(); i++) {

                    String checkQuery = "INSERT INTO sales (customerId, movieID, saleDate) VALUES (?, ?, ?)";
                    PreparedStatement checkStatement = conn.prepareStatement(checkQuery);
                    checkStatement.setString(1, checkoutRs.getString("id"));
                    checkStatement.setString(2, cart.getMovie(i).getId());
                    checkStatement.setString(3, LocalDate.now().toString());

                    for (int j=0; j<cart.getMovie(i).getQuantity(); j++) {
                        checkStatement.executeUpdate();
                    }

                    checkStatement.close();
                }

                if (cart != null) {
                    cart.emptyCart();
                }
                responseJsonObject.addProperty("status", "success");
                responseJsonObject.addProperty("message", "success");
            } else {
                responseJsonObject.addProperty("status", "fail");
                request.getServletContext().log("Checkout failed");

                responseJsonObject.addProperty("message", "Credit card information not found");
            }
            checkoutStatement.close();
            checkoutRs.close();

            out.write(responseJsonObject.toString());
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
