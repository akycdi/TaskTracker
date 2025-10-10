package com.tasktracker.controller;

import com.tasktracker.dto.UserDTO;
import com.tasktracker.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public UserDTO me(@AuthenticationPrincipal UserDetails userDetails) {
        return userService.getByUsername(userDetails.getUsername());
    }

    @PutMapping("/me")
    public UserDTO update(@AuthenticationPrincipal UserDetails userDetails, @RequestBody UserDTO dto) {
        return userService.updateProfile(userDetails.getUsername(), dto);
    }

    @GetMapping("/{id}")
    public UserDTO getById(@PathVariable Long id) {
        // convenience endpoint
        return userService.getById(id);
    }
}