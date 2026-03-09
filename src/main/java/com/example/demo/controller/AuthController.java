package com.example.demo.controller;

import com.example.demo.entity.User;
import com.example.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpSession;
import java.io.File;
import java.io.IOException;
import java.util.UUID;

@Controller
public class AuthController {

    private final UserService userService;

    @Autowired
    public AuthController(UserService userService) {
        this.userService = userService;
    }

   
    @GetMapping("/login")
    public String loginPage() {
        return "Home";
    }
    
    @PostMapping("/register/basic")
    public String handleRegister(@RequestParam String email,
                                 @RequestParam String password,
                                 Model model,
                                 HttpSession session) {
        try {
           
            if (userService.findByEmail(email).isPresent()) {
                model.addAttribute("registerError", "Email already registered.");
                model.addAttribute("showRegisterModal", true);
                return "Home";
            }

           
            User newUser = new User();
            newUser.setEmail(email);
            newUser.setPassword(password); // Ideally hash this

           
            userService.registerUser(newUser);

           
            session.setAttribute("loggedInUser", newUser);
            model.addAttribute("user", newUser);

            return "Home";

        } catch (Exception e) {
            model.addAttribute("registerError", "Registration failed: " + e.getMessage());
            model.addAttribute("showRegisterModal", true);
            return "Home";
        }
    }

   
    @PostMapping("/login")
    public String login(@RequestParam String email,
                        @RequestParam String password,
                        Model model,
                        HttpSession session) {
        if (email.equals("admin@void.com") && password.equals("admin123")) {
            session.setAttribute("adminUser", email);
            return "redirect:/admin";
        }

        try {
            User user = userService.login(email, password);
            session.setAttribute("loggedInUser", user);

            if (user.getName() == null || user.getAddress() == null ||
                user.getMobileNumber() == null || user.getProfileImage() == null) {
                model.addAttribute("showCompleteProfileModal", true);
            }

            model.addAttribute("user", user);
            return "Home";

        } catch (IllegalArgumentException e) {
            model.addAttribute("loginError", e.getMessage());
            model.addAttribute("showLoginModal", true);
            return "Home";
        }
    }


    @PostMapping("/register")
    public String register(@RequestParam String name,
                           @RequestParam String email,
                           @RequestParam String password,
                           @RequestParam String mobileNumber,
                           @RequestParam String address,
                           @RequestParam(value = "profileImage", required = false) MultipartFile profileImage,
                           Model model,
                           HttpSession session) {

        try {
            User newUser = new User();
            newUser.setName(name);
            newUser.setEmail(email);
            newUser.setPassword(password);
            newUser.setMobileNumber(mobileNumber);
            newUser.setAddress(address);

           
            if (profileImage != null && !profileImage.isEmpty()) {
                String fileName = UUID.randomUUID() + "_" + profileImage.getOriginalFilename();
                String uploadDir = System.getProperty("user.dir") + "/uploads/";
                File dir = new File(uploadDir);
                if (!dir.exists()) dir.mkdirs();

                File destFile = new File(dir, fileName);
                profileImage.transferTo(destFile);

                newUser.setProfileImage("/uploads/" + fileName);
            }

            userService.registerUser(newUser);
            session.setAttribute("loggedInUser", newUser);

            model.addAttribute("user", newUser);
            return "Home";

        } catch (IllegalArgumentException | IOException e) {
            model.addAttribute("registerError", e.getMessage());
            model.addAttribute("showRegisterModal", true);
            return "Home";
        }
    }

 
    @GetMapping("/profile")
    public String profilePage(HttpSession session, Model model) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) return "redirect:/login";

        model.addAttribute("user", loggedInUser);
        return "profile";
    }

    
    @PostMapping("/profile/update")
    public String updateProfile(@RequestParam String name,
                                @RequestParam String mobileNumber,
                                @RequestParam String address,
                                @RequestParam(value = "profileImage", required = false) MultipartFile profileImage,
                                HttpSession session,
                                Model model) {
        try {
            User loggedInUser = (User) session.getAttribute("loggedInUser");
            if (loggedInUser == null) return "redirect:/login";

           
            loggedInUser.setName(name);
            loggedInUser.setMobileNumber(mobileNumber);
            loggedInUser.setAddress(address);

            
            if (profileImage != null && !profileImage.isEmpty()) {
                String fileName = UUID.randomUUID() + "_" + profileImage.getOriginalFilename();
                String uploadDir = System.getProperty("user.dir") + "/uploads/";
                File dir = new File(uploadDir);
                if (!dir.exists()) dir.mkdirs();

                File destFile = new File(dir, fileName);
                profileImage.transferTo(destFile);

                loggedInUser.setProfileImage("/uploads/" + fileName);
            }

            
            User updatedUser = userService.updateUser(loggedInUser);
            session.setAttribute("loggedInUser", updatedUser);
            model.addAttribute("user", updatedUser);

            return "redirect:/profile";
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("updateError", "Failed to update profile: " + e.getMessage());
            return "profile";
        }
    }


    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/home";
    }
}