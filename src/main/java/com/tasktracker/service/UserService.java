package com.tasktracker.service;

import org.springframework.stereotype.Service;

import com.tasktracker.dto.UserDTO;
import com.tasktracker.entity.User;
import com.tasktracker.repository.UserRepository;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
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
}