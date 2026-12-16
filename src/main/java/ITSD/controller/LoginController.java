package ITSD.controller;

import ITSD.service.LoginService;
import ITSD.viewModel.LoginViewModel;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class LoginController {

    LoginService loginService;

    public LoginController(LoginService loginService) {
        this.loginService = loginService;
    }

    @GetMapping("/login")
    public String loginGet(Model model) {
        model.addAttribute("vmLogin", new LoginViewModel());
        return "login";
    }

    @PostMapping("/login")
    public String loginPost(@ModelAttribute("vmLogin") LoginViewModel vmLogin,
                            BindingResult result) {
        IO.println("Login:" + vmLogin);
        if (!loginService.authenticate(vmLogin)) {
            IO.println("  failed");
            result.rejectValue("username", "failed", "Login failed");
            return "login";
        }
        return "redirect:/";
    }

    @GetMapping("/logout")
    public String logout() {
        loginService.logout();
        return "redirect:/";
    }

    @GetMapping("/register")
    public String registerGet(Model model) {
        model.addAttribute("vmLogin", new LoginViewModel());
        return "register";
    }

    @PostMapping("/register")
    public String registerPost(@Valid @ModelAttribute("vmLogin")
                               LoginViewModel vmUser, BindingResult result) {

        IO.println("Register:" + vmUser);

        if (result.hasErrors()) {
            IO.println("  Valid check failed");
            for (ObjectError error : result.getAllErrors())
                IO.println("  " + error);
        }
        if (!vmUser.getPassword().equals(vmUser.getPassword2())) {
            IO.println("  not match");
            result.rejectValue("password", "noMatch", "Passwords do not match");
        }
        if (vmUser.getEmail().equals("") && vmUser.getUsername().equals("")) {
            result.rejectValue("email", "noMatch",
                               "you must supply either an email or username");
            result.rejectValue("username", "noMatch",
                               "you must spply either an email or a username");
        }

        if (result.hasErrors())
            return "register";

        if (!loginService.register(vmUser)) {
            IO.println("  dbError");
            result.rejectValue("username", "dbError", "Unable to Save");
            return "register";
        }

        // register success
        return "redirect:/";
    }
}
