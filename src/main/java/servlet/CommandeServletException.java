package servlet;

import jakarta.servlet.annotation.WebServlet;

@WebServlet("/CommandeServletException")
public class CommandeServletException extends Exception {
       
    public CommandeServletException(String message) {
        super(message);
    }
}
