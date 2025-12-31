package com.example.rbac.controller;


import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.example.rbac.models.Permission;
import com.example.rbac.models.Role;
import com.example.rbac.models.User;
import com.example.rbac.repository.PermissionRepository;
import com.example.rbac.repository.RoleRepository;
import com.example.rbac.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {
	@Autowired
    private RoleRepository roleRepo;
	@Autowired
    private UserRepository userRepo;
	@Autowired
	private PermissionRepository permissionRepo;
	@Autowired
    private PasswordEncoder passwordEncoder;
	 @Override
	    public void run(String... args) {

	        // Creazione permessi
	        Permission read = new Permission(null, "READ_USERS");
	        Permission create = new Permission(null, "CREATE_USERS");
	        
	     // Salvo i permessi prima
	        permissionRepo.saveAll(List.of(read, create)); 

	        // Creazione ruoli
	        Set<Permission> adminPermissions = new HashSet<>();
	        adminPermissions.add(read);
	        adminPermissions.add(create);

	        Set<Permission> userPermissions = new HashSet<>();
	        userPermissions.add(read);

	        Role admin = new Role(null, "ADMIN", adminPermissions);
	        Role user = new Role(null, "USER", userPermissions);

	        // Creazione utenti
	        Set<Role> adminRoles = new HashSet<>();
	        adminRoles.add(admin);
	        User adminUser = new User(null, "admin", passwordEncoder.encode("admin123"), adminRoles);

	        Set<Role> userRoles = new HashSet<>();
	        userRoles.add(user);
	        User normalUser = new User(null, "user", passwordEncoder.encode("user123"), userRoles);

	        // Salvataggio nel DB
	        roleRepo.saveAll(List.of(admin, user));
	        userRepo.saveAll(List.of(adminUser, normalUser));
	    }
	}