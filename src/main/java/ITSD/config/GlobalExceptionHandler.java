package ITSD.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

@ControllerAdvice
public class GlobalExceptionHandler {

//    NOTE: this exception handler catches errors inside Java code
//    it does NOT catch errors that occur when processing HTML Templates :(

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleException(Exception ex, Model model, HttpServletRequest request) {

        if (!request.getRequestURI().contains("favicon")) {
            IO.println();
            IO.println("*** EXCEPTION ***");
            IO.println("URI: " + request.getRequestURI());
            IO.println("Method: " + request.getMethod());
            IO.println("Exception: " + ex.getClass().getName());
            IO.println("Message: " + ex.getMessage());
            if (ex.getCause() != null)
                IO.println("InnerException: " + ex.getCause().getMessage());
            IO.println();
        }

        model.addAttribute("URI", request.getRequestURI());
        model.addAttribute("Method", request.getMethod());
        model.addAttribute("Exception", ex.getClass().getName());
        model.addAttribute("ErrorMessage", ex.getMessage());

        return "unhandledError";
    }

}
