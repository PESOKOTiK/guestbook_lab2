package sumdu.edu.ua.core.domain;

public class User {
    private Long id;
    private String username;
    private String password;
    private String role;
    private String email;
    private boolean enabled = true;
    private String confirmationCode;

    public User() {
    }

    public User(Long id, String username, String password, String role) {
        this(id, username, password, role, null, true, null);
    }

    public User(Long id, String username, String password, String role,
                String email, boolean enabled, String confirmationCode) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
        this.email = email;
        this.enabled = enabled;
        this.confirmationCode = confirmationCode;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public String getConfirmationCode() { return confirmationCode; }
    public void setConfirmationCode(String confirmationCode) { this.confirmationCode = confirmationCode; }
}
