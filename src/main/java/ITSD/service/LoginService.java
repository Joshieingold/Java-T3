package ITSD.service;

import ITSD.entity.Customer;
import ITSD.repository.CustomerRepo;
import ITSD.viewModel.LoginViewModel;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class LoginService {

    public static final LoginViewModel autoLoginUser =
        new LoginViewModel("joshieingold", "123");

    public static final String SESSION_USER_ID = "PizzaUserID";

    PasswordEncoder passwordEncoder;
    CustomerRepo customerRepo;
    HttpSession session;

    public LoginService(PasswordEncoder passwordEncoder,
                        CustomerRepo customerRepo, HttpSession session) {
        this.passwordEncoder = passwordEncoder;
        this.customerRepo = customerRepo;
        this.session = session;
    }

    public boolean register(LoginViewModel vmLogin) {
        Customer c = new Customer();
        c.setCustomerName(vmLogin.getUsername());
        c.setEmail(vmLogin.getEmail());
        c.setPasswordHash(passwordEncoder.encode(vmLogin.getPassword()));
        try {
            customerRepo.save(c);
            setUserId(c.getId());
            IO.println("Register Success");
            return true;
        } catch (Exception ex) {
            IO.println("User Save failed:" + ex.getMessage());
            return false;
        }
    }

    public boolean userExists(String username) {
        Customer dbUser = customerRepo.findByCustomerName(username);
        if (dbUser == null)
            return false;
        IO.println("Existing Username:" + dbUser);
        return true;
    }

    public boolean emailExists(String email) {
        Customer dbUser = customerRepo.findByEmail(email);
        if (dbUser == null)
            return false;
        IO.println("Existing User Email:" + dbUser);
        return true;
    }

    public boolean authenticate(LoginViewModel vmLogin) {
        if (vmLogin == null)
            return false;
        Customer dbUser =
            customerRepo.findByCustomerName(vmLogin.getUsername());
        // TODO: Step 6 - allow username or email
        if (dbUser == null)
            return false;
        if (!isValidPassword(vmLogin.getPassword(), dbUser.getPasswordHash()))
            return false;

        // Success !
        setUserId(dbUser.getId());
        IO.println("Login Success !");
        return true;
    }

    public void logout() {
        IO.println("Logout");
        session.invalidate();
    }

    public boolean isLoggedIn() { return getUserId() != 0; }

    public Customer getCustomer() {
        int id = getUserId();
        if (id <= 0)
            return null;
        return customerRepo.findById(id);
    }

    public boolean updateCustomer(Customer c) {
        try {
            customerRepo.save(c);
            return true;
        } catch (Exception ex) {
            IO.println("updateCustomer:" + ex.getMessage());
            return false;
        }
    }

    // ****** private methods ******

    private boolean isValidPassword(String plainTextPassword,
                                    String hashedPassword) {
        return passwordEncoder.matches(plainTextPassword, hashedPassword);
    }

    private static boolean bFirst = true;
    private int getUserId() {
        // auto-login (runs first time only)
        if (bFirst) {
            bFirst = false;
            Customer me =
                customerRepo.findByCustomerName(autoLoginUser.getUsername());
            if (me != null) {
                IO.println("auto login");
                setUserId(me.getId());
                return me.getId();
            }
        }
        Object obj = session.getAttribute(SESSION_USER_ID);
        if (obj == null)
            return 0;
        return (int)obj;
    }

    private void setUserId(int userId) {
        session.invalidate(); // to prevent Session Fixation
        session.setAttribute(SESSION_USER_ID, userId);
    }
}
