package com.example.demo.service;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // ✅ Register a new user
    public User registerUser(User user) {
        Optional<User> existingUser = userRepository.findByEmail(user.getEmail());
        if (existingUser.isPresent()) {
            throw new IllegalArgumentException("Email already registered: " + user.getEmail());
        }
        return userRepository.save(user);
    }

    // ✅ Login user
    public User login(String email, String password) {
        Optional<User> userOptional = userRepository.findByEmail(email);

        if (userOptional.isEmpty()) {
            throw new IllegalArgumentException("Account does not exist for email: " + email);
        }

        User user = userOptional.get();

        if (!user.getPassword().equals(password)) {
            throw new IllegalArgumentException("Wrong password for email: " + email);
        }

        return user; // ✅ Session will store this user
    }

    // ✅ Update existing user profile
    public User updateUser(User updatedUser) {
        if (updatedUser.getId() == null) {
            throw new IllegalArgumentException("Cannot update user without an ID");
        }

        Optional<User> existingUserOpt = userRepository.findById(updatedUser.getId());
        if (existingUserOpt.isEmpty()) {
            throw new IllegalArgumentException("User not found with ID: " + updatedUser.getId());
        }

        User existingUser = existingUserOpt.get();

        // ✅ Update only fields that are not null (keeps old values if not provided)
        if (updatedUser.getName() != null) existingUser.setName(updatedUser.getName());
        if (updatedUser.getMobileNumber() != null) existingUser.setMobileNumber(updatedUser.getMobileNumber());
        if (updatedUser.getAddress() != null) existingUser.setAddress(updatedUser.getAddress());
        if (updatedUser.getProfileImage() != null) existingUser.setProfileImage(updatedUser.getProfileImage());

        return userRepository.save(existingUser); // ✅ Persist updated info
    }

    // ✅ Find user by email
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    // ✅ Find user by ID
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }
}