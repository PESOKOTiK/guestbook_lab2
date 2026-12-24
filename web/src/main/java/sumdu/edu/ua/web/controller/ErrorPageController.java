package sumdu.edu.ua.web.controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class ErrorPageController implements ErrorController {

    @RequestMapping("/403")
    public String accessDenied(HttpServletRequest request, HttpServletResponse response, Model model) {
        response.setStatus(HttpStatus.FORBIDDEN.value());
        Object deniedPath = request.getAttribute("deniedPath");
        model.addAttribute("deniedPath", deniedPath != null ? deniedPath.toString() : request.getRequestURI());
        return "error/403";
    }

    @RequestMapping("/404")
    public String notFound(HttpServletRequest request, HttpServletResponse response, Model model) {
        response.setStatus(HttpStatus.NOT_FOUND.value());
        Object originalUri = request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI);
        model.addAttribute("requestedPath", originalUri != null ? originalUri.toString() : request.getRequestURI());
        model.addAttribute("errorMessage", "Запитану сторінку або ресурс не знайдено.");
        return "error/404";
    }

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, HttpServletResponse response, Model model) {
        Object statusAttr = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        int statusCode = (statusAttr != null) ? Integer.parseInt(statusAttr.toString()) : 500;
        Object originalUri = request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI);
        String path = (originalUri != null) ? originalUri.toString() : request.getRequestURI();

        if (statusCode == HttpStatus.FORBIDDEN.value()) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            model.addAttribute("deniedPath", path);
            return "error/403";
        }
        if (statusCode == HttpStatus.NOT_FOUND.value()) {
            response.setStatus(HttpStatus.NOT_FOUND.value());
            model.addAttribute("requestedPath", path);
            model.addAttribute("errorMessage", "Сторінку за адресою " + path + " не знайдено.");
            return "error/404";
        }
        response.setStatus(statusCode);
        model.addAttribute("requestedPath", path);
        model.addAttribute("errorMessage", "Сталася помилка (HTTP " + statusCode + ").");
        return "error/404";
    }
}
