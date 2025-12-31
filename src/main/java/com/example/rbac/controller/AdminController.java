package com.example.rbac.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin")
public class AdminController {
    @GetMapping("/users")
    @PreAuthorize("hasAuthority('READ_USERS')")
    public String getUsers() {
        return "Listing all users...";
    }
    @PostMapping("/users")
    @PreAuthorize("hasAuthority('CREATE_USERS')")
    public String createUser() {
        return "User created!";
    }
}
