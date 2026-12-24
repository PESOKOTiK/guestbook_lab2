package sumdu.edu.ua.web.config;

import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.util.matcher.NegatedRequestMatcher;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private static final Logger auditLog = LoggerFactory.getLogger("SECURITY_AUDIT");

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf
                .ignoringRequestMatchers(
                    new AntPathRequestMatcher("/api/**"),
                    new AntPathRequestMatcher("/h2-console/**")
                )
            )
            .headers(headers -> headers
                .frameOptions(frame -> frame.sameOrigin())
            )
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/css/**", "/js/**", "/images/**").permitAll()
                .requestMatchers("/login", "/register", "/confirm", "/403", "/404", "/error").permitAll()
                .requestMatchers("/h2-console/**").hasRole("ADMIN")
                .requestMatchers("/books/add", "/books/*/edit", "/books/*/delete", "/comments/*/delete").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/books", "/books/*", "/comments/**", "/users/*/comments").hasAnyRole("USER", "ADMIN")
                .requestMatchers(HttpMethod.POST, "/books/*/comments").hasAnyRole("USER", "ADMIN")
                .requestMatchers("/books/**", "/api/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/books", true)
                .failureHandler((request, response, exception) -> {
                    if (exception instanceof DisabledException) {
                        response.sendRedirect("/login?disabled");
                    } else {
                        response.sendRedirect("/login?error");
                    }
                })
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )
            .httpBasic(Customizer.withDefaults())
            .exceptionHandling(ex -> ex
                .defaultAuthenticationEntryPointFor(
                    (request, response, authException) -> {
                        auditLog.warn("[SECURITY AUDIT] 401 UNAUTHORIZED API access attempt: {} {}",
                                request.getMethod(), request.getRequestURI());
                        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                        response.setHeader("WWW-Authenticate", "Basic realm=\"BookCatalogAPI\"");
                        response.setContentType("application/json;charset=UTF-8");
                        response.getWriter().write(
                                "{\"status\":401,\"error\":\"Unauthorized\",\"message\":\"Доступ до API заборонено без автентифікації\",\"path\":\""
                                        + request.getRequestURI() + "\"}"
                        );
                    },
                    new AntPathRequestMatcher("/api/**")
                )
                .defaultAuthenticationEntryPointFor(
                    new LoginUrlAuthenticationEntryPoint("/login"),
                    new NegatedRequestMatcher(new AntPathRequestMatcher("/api/**"))
                )
                .defaultAccessDeniedHandlerFor(
                    (request, response, accessDeniedException) -> {
                        String user = request.getUserPrincipal() != null ? request.getUserPrincipal().getName() : "anonymous";
                        auditLog.warn("[SECURITY AUDIT] 403 FORBIDDEN API access: user='{}', {} {}",
                                user, request.getMethod(), request.getRequestURI());
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        response.setContentType("application/json;charset=UTF-8");
                        response.getWriter().write(
                                "{\"status\":403,\"error\":\"Forbidden\",\"message\":\"Недостатньо прав доступу (потрібна роль ADMIN)\",\"path\":\""
                                        + request.getRequestURI() + "\"}"
                        );
                    },
                    new AntPathRequestMatcher("/api/**")
                )
                .defaultAccessDeniedHandlerFor(
                    (request, response, accessDeniedException) -> {
                        String user = request.getUserPrincipal() != null ? request.getUserPrincipal().getName() : "anonymous";
                        auditLog.warn("[SECURITY AUDIT] 403 FORBIDDEN Web access: user='{}', {} {}",
                                user, request.getMethod(), request.getRequestURI());
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        request.setAttribute("deniedPath", request.getRequestURI());
                        request.getRequestDispatcher("/403").forward(request, response);
                    },
                    new NegatedRequestMatcher(new AntPathRequestMatcher("/api/**"))
                )
            );

        return http.build();
    }
}
