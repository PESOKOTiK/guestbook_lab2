package sumdu.edu.ua.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.User;
import sumdu.edu.ua.core.service.BookService;
import sumdu.edu.ua.core.service.UserService;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.logout;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = SpringBootBookApp.class)
@AutoConfigureMockMvc
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BookService bookService;

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void guestShouldBeRedirectedToLoginForBooksAndAllowedForStaticAndAuthPages() throws Exception {
        mockMvc.perform(get("/books"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));

        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Вхід у систему")));

        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Реєстрація користувача")));

        mockMvc.perform(get("/css/style.css"))
                .andExpect(status().isOk());
    }

    @Test
    void guestShouldGet401UnauthorizedForApiBooks() throws Exception {
        mockMvc.perform(get("/api/books"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().string(containsString("\"status\":401")));
    }

    @Test
    void seededAdminAndUserShouldAuthenticateAndLogoutCorrectly() throws Exception {
        mockMvc.perform(formLogin("/login").user("pesokotik").password("admin123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/books"))
                .andExpect(authenticated().withUsername("pesokotik").withRoles("ADMIN"));

        mockMvc.perform(formLogin("/login").user("evgenia").password("user123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/books"))
                .andExpect(authenticated().withUsername("evgenia").withRoles("USER"));

        mockMvc.perform(logout("/logout"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout"))
                .andExpect(unauthenticated());
    }

    @Test
    void registrationShouldHashPasswordAssignUserRoleAndRequireConfirmation() throws Exception {
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("username", "lab9_tester")
                        .param("email", "lab9@sumdu.edu.ua")
                        .param("password", "secret123")
                        .param("confirmPassword", "secret123"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/confirm?code=")));

        User saved = userService.findByUsername("lab9_tester");
        assertEquals("ROLE_USER", saved.getRole());
        assertFalse(saved.isEnabled(), "New user must confirm account before login");
        assertNotEquals("secret123", saved.getPassword());
        assertTrue(passwordEncoder.matches("secret123", saved.getPassword()));
        assertNotNull(saved.getConfirmationCode());

        // Login before confirmation -> disabled
        mockMvc.perform(formLogin("/login").user("lab9_tester").password("secret123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?disabled"))
                .andExpect(unauthenticated());

        // Confirm account via /confirm?code=...
        mockMvc.perform(get("/confirm").param("code", saved.getConfirmationCode()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?confirmed"));

        // Login after confirmation succeeds
        mockMvc.perform(formLogin("/login").user("lab9_tester").password("secret123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/books"))
                .andExpect(authenticated().withUsername("lab9_tester").withRoles("USER"));
    }

    @Test
    @WithMockUser(username = "evgenia", roles = "USER")
    void userRoleShouldViewBooksAndHideAdminButtonsAndGet403OnAdminRoutes() throws Exception {
        mockMvc.perform(get("/books"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("evgenia")))
                .andExpect(content().string(containsString("Вийти")))
                .andExpect(content().string(not(containsString("+ Додати книгу"))))
                .andExpect(content().string(not(containsString("btn-danger"))));

        mockMvc.perform(get("/books/1"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/users/1/comments"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/books/add"))
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/403"));

        mockMvc.perform(post("/books/1/delete").with(csrf()))
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/403"));

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    @WithMockUser(username = "pesokotik", roles = "ADMIN")
    void adminRoleShouldSeeAdminButtonsAndPerformBookCrudAndApi() throws Exception {
        mockMvc.perform(get("/books"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("pesokotik")))
                .andExpect(content().string(containsString("+ Додати книгу")))
                .andExpect(content().string(containsString("Видалити")))
                .andExpect(content().string(containsString("Вийти")));

        mockMvc.perform(get("/books/add"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().string(containsString("Clean Architecture")));
    }

    @Test
    void apiBasicAuthShouldWorkForAdminAndReturn403ForUser() throws Exception {
        mockMvc.perform(get("/api/books").with(httpBasic("pesokotik", "admin123")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Clean Architecture")));

        mockMvc.perform(get("/api/books").with(httpBasic("evgenia", "user123")))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "evgenia", roles = "USER")
    void preAuthorizeOnBookServiceShouldBlockUserAndAllowRead() {
        assertFalse(bookService.findAll().isEmpty());
        Book unauthorizedBook = new Book(null, "Blocked Book", "User", 2024, "Should fail");
        assertThrows(AccessDeniedException.class, () -> bookService.save(unauthorizedBook));
        assertThrows(AccessDeniedException.class, () -> bookService.delete(1L));
    }

    @Test
    @WithMockUser(username = "evgenia", roles = "USER")
    void nonExistentBookShouldRenderCustom404Page() throws Exception {
        mockMvc.perform(get("/books/99999"))
                .andExpect(status().isNotFound())
                .andExpect(content().string(containsString("404")))
                .andExpect(content().string(containsString("Сторінку не знайдено")));
    }
}
