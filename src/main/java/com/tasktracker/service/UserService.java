package com.tasktracker.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.tasktracker.dto.UserDTO;
import com.tasktracker.entity.User;
import com.tasktracker.repository.UserRepository;

@Service
public class UserService {
    final UserRepository userRepository;
    final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserDTO toDTO(User u) {
        UserDTO d = new UserDTO();
        d.setId(u.getId()); d.setUsername(u.getUsername()); d.setEmail(u.getEmail());
        return d;
    }

    public UserDTO getByUsername(String username) {
        User u = userRepository.findByUsername(username).orElseThrow();
        return toDTO(u);
    }

    public UserDTO getById(Long id) {
        User u = userRepository.findById(id).orElseThrow();
        return toDTO(u);
    }

    public UserDTO updateProfile(String username, UserDTO dto) {
        User u = userRepository.findByUsername(username).orElseThrow();
        if (dto.getEmail() != null) u.setEmail(dto.getEmail());
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            u.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        User saved = userRepository.save(u);
        return toDTO(saved);
    }
}