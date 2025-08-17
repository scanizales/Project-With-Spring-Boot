package com.sofia.demo.controllers;


import com.sofia.demo.entities.User;
import com.sofia.demo.repositories.UserRepository;
import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class RegisterController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public RegisterController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/register")
    public String showRegistrationForm() {
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute User user, BindingResult result, @RequestParam String confirmPassword, Model model) {

        String route = "register";

        try {
            if (user.getUsername().isEmpty() || user.getUsername().isBlank()){
                model.addAttribute("error", "Por favor, ingrese un usuario");
                return route;}

            if (user.getPassword().length() < 8){
                model.addAttribute("error", "La contraseña debe contener al menos 8 digítos");
                return route;}

            if (result.hasErrors()) {
                model.addAttribute("error", result.getFieldError("username").getDefaultMessage());
                return route;}

            if (!user.getPassword().equals(confirmPassword)) {
                model.addAttribute("error", "Las contraseñas no coinciden");
                return route;}

            if (userRepository.findByUsername(user.getUsername()).isPresent()) {
                model.addAttribute("error", "El usuario ya existe");
                return route;}

            user.setPassword(passwordEncoder.encode(user.getPassword()));
            userRepository.save(user);
            return "redirect:/login?registerSuccess";

        }catch(Exception e){
            model.addAttribute("error", "Lo sentimos en este momento no es posible registrarse, intente de nuevo más tarde.");
            return route;
        }
    }
}
