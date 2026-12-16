package ITSD.viewModel;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

// LoginViewModel is used for Login & Register
public class LoginViewModel {

    @Size(min=4, max=24)
    String username = "";

    @Size(min=4, max=24)
    String password = "";

    @NotEmpty
    String password2 = "";

    @Email
    String email = "";

    public LoginViewModel() {
    }

    public LoginViewModel(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username==null ? "" : username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password==null ? "" : password; }

    public String getPassword2() { return password2; }
    public void setPassword2(String password2) { this.password2 = password2==null ? "" : password2;}

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email==null ? "" : email; }

    @Override
    public String toString() {
        return "{" +
                "name='" + username + '\'' +
                ", email='" + email + '\'' +
                '}';
    }
}
