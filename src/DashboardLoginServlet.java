import com.google.gson.JsonObject;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jasypt.util.password.StrongPasswordEncryptor;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@WebServlet(name = "DashboardLoginServlet", urlPatterns = "/api/_dashboard/login")
public class DashboardLoginServlet extends HttpServlet {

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
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {

        // Output stream to STDOUT
        PrintWriter out = response.getWriter();
        JsonObject responseJsonObject = new JsonObject();

        /*// Get reCAPTCHA response
        String gRecaptchaResponse = request.getParameter("g-recaptcha-response");
        System.out.println("gRecaptchaResponse=" + gRecaptchaResponse);

        // Verify reCAPTCHA
        try {
            RecaptchaVerifyUtils.verify(gRecaptchaResponse);
        } catch (Exception e) {
            responseJsonObject.addProperty("status", "fail");
            request.getServletContext().log(e.getMessage());
            responseJsonObject.addProperty("message", "reCAPTCHA Verification Error: Please do reCAPTCHA.");

            out.write(responseJsonObject.toString());
            out.close();
            return;
        }*/

        // Login
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        // Get a connection from dataSource and let resource manager close the connection after usage.
        try (Connection conn = dataSource.getConnection()) {

            // Check if username and password in database
            String loginQuery = "SELECT * FROM customers WHERE email = ? AND password = ?";
            PreparedStatement loginStatement = conn.prepareStatement(loginQuery);
            loginStatement.setString(1, username);
            loginStatement.setString(2, password);

            ResultSet loginRs = loginStatement.executeQuery();

            boolean success = false;
            if (loginRs.next()) {
                // Login success:

                // set this user into the session
                request.getSession().setAttribute("user", new User(username, "customer"));
                responseJsonObject.addProperty("status", "success");
                responseJsonObject.addProperty("message", "success");

            } else {
                responseJsonObject.addProperty("status", "fail");
                // Log to localhost log
                request.getServletContext().log("Login failed");

                // Check if username exists for error messages
                String checkQuery = "SELECT * FROM customers WHERE email = ?";
                PreparedStatement checkStatement = conn.prepareStatement(checkQuery);
                checkStatement.setString(1, username);

                ResultSet checkRs = checkStatement.executeQuery();

                if (checkRs.next()) { // User exists but wrong password
                    responseJsonObject.addProperty("message", "Incorrect password");
                } else {
                    responseJsonObject.addProperty("message", "User " + username + " doesn't exist");
                }

                checkStatement.close();
                checkRs.close();
            }
            loginStatement.close();
            loginRs.close();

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


// Login w/ recaptcha
/*
// Login
String username = request.getParameter("username");
String password = request.getParameter("password");

// Get a connection from dataSource and let resource manager close the connection after usage.
        try (Connection conn = dataSource.getConnection()) {

// Check if username and password in database
String loginQuery = "SELECT * FROM employees WHERE email = ?";
PreparedStatement loginStatement = conn.prepareStatement(loginQuery);
            loginStatement.setString(1, username);

ResultSet loginRs = loginStatement.executeQuery();

boolean success = false;
            if (loginRs.next()) {
// Login success:

// set this user into the session
String encryptedPassword = loginRs.getString("password");
success = new StrongPasswordEncryptor().checkPassword(password, encryptedPassword);

                if (success) {
        request.getSession().setAttribute("user", new User(username, "employee"));
        responseJsonObject.addProperty("status", "success");
                    responseJsonObject.addProperty("message", "success");
                } else {
                        responseJsonObject.addProperty("status", "fail");
                    request.getServletContext().log("Login failed");
                    responseJsonObject.addProperty("message", "Incorrect password");
                }

                        } else {
                        // Login fail
                        responseJsonObject.addProperty("status", "fail");
// Log to localhost log
                request.getServletContext().log("Login failed");
                responseJsonObject.addProperty("message", "User " + username + " doesn't exist");
            }
                    loginStatement.close();
            loginRs.close();

            out.write(responseJsonObject.toString());*/
