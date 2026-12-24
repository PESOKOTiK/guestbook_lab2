package sumdu.edu.ua.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import sumdu.edu.ua.core.domain.User;
import sumdu.edu.ua.core.exception.BusinessRuleConflictException;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.exception.ValidationException;
import sumdu.edu.ua.core.service.UserService;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginPage(@RequestParam(value = "error", required = false) String error,
                            @RequestParam(value = "logout", required = false) String logout,
                            @RequestParam(value = "confirmed", required = false) String confirmed,
                            @RequestParam(value = "disabled", required = false) String disabled,
                            @RequestParam(value = "confirmError", required = false) String confirmError,
                            Model model) {
        if (error != null) {
            model.addAttribute("errorMessage", "Невірний логін або пароль. Спробуйте ще раз.");
        }
        if (disabled != null) {
            model.addAttribute("errorMessage", "Акаунт ще не підтверджено. Перейдіть за посиланням підтвердження (/confirm?code=...).");
        }
        if (confirmError != null) {
            model.addAttribute("errorMessage", "Недійсний або вже використаний код підтвердження акаунту.");
        }
        if (logout != null) {
            model.addAttribute("successMessage", "Ви успішно вийшли з системи.");
        }
        if (confirmed != null) {
            model.addAttribute("successMessage", "Акаунт успішно підтверджено! Тепер ви можете увійти.");
        }
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerForm() {
        return "auth/register";
    }

    @PostMapping("/register")
    public String registerUser(@RequestParam("username") String username,
                               @RequestParam("password") String password,
                               @RequestParam(value = "confirmPassword", required = false) String confirmPassword,
                               @RequestParam(value = "email", required = false) String email,
                               Model model) {
        if (confirmPassword != null && !confirmPassword.equals(password)) {
            model.addAttribute("errorMessage", "Паролі не співпадають.");
            model.addAttribute("username", username);
            model.addAttribute("email", email);
            return "auth/register";
        }
        try {
            User created = userService.register(username, password, email);
            model.addAttribute("registeredUser", created);
            model.addAttribute("confirmUrl", "/confirm?code=" + created.getConfirmationCode());
            return "auth/register-success";
        } catch (ValidationException | BusinessRuleConflictException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("username", username);
            model.addAttribute("email", email);
            return "auth/register";
        }
    }

    @GetMapping("/confirm")
    public String confirmAccount(@RequestParam("code") String code) {
        try {
            userService.confirmAccount(code);
            return "redirect:/login?confirmed";
        } catch (ValidationException | NotFoundException ex) {
            return "redirect:/login?confirmError";
        }
    }
}
