# RBAC (Role-Based Access Control) Application

## Overview

This is a Spring Boot application that implements a Role-Based Access Control (RBAC) system. RBAC is a security model that restricts system access to authorized users based on their roles within an organization.

## Table of Contents

- [Features](#features)
- [Technologies](#technologies)
- [Architecture](#architecture)
- [Setup and Installation](#setup-and-installation)
- [Configuration](#configuration)
- [Database Structure](#database-structure)
- [Authentication and Authorization](#authentication-and-authorization)
- [API Endpoints](#api-endpoints)
- [Data Model](#data-model)
- [Security Configuration](#security-configuration)
- [Usage Examples](#usage-examples)
- [Extending the Application](#extending-the-application)
- [Troubleshooting](#troubleshooting)

## Features

- User management with roles and permissions
- Role-based access control
- Secure password storage with BCrypt
- RESTful API endpoints
- In-memory H2 database for development
- Automatic data loading on startup
- Spring Security integration

## Technologies

- **Spring Boot 4.0.1**: Application framework
- **Spring Security**: Authentication and authorization
- **Spring Data JPA**: Database access
- **H2 Database**: In-memory database
- **Lombok**: Code generation
- **BCrypt**: Password hashing
- **Maven**: Build tool

## Architecture

The application follows a layered architecture:

1. **Presentation Layer**: REST controllers
2. **Service Layer**: Business logic
3. **Persistence Layer**: JPA repositories
4. **Domain Layer**: Entity models

## Setup and Installation

### Prerequisites

- Java 21 or higher
- Maven 3.6.3 or higher
- Git (optional)

### Installation Steps

1. Clone the repository:
   ```bash
   git clone https://github.com/your-repository/rbac.git
   cd rbac
   ```

2. Build the project:
   ```bash
   mvn clean install
   ```

3. Run the application:
   ```bash
   mvn spring-boot:run
   ```

4. Access the application at `http://localhost:8080`

## Configuration

The main configuration file is `src/main/resources/application.properties`. Currently, it only contains:

```properties
spring.application.name=rbac
```

Additional configurations can be added as needed.

## Database Structure

The application uses an H2 in-memory database with the following tables:

### Users Table

- `id`: Primary key (auto-generated)
- `username`: Unique username
- `password`: Hashed password

### Roles Table

- `id`: Primary key (auto-generated)
- `name`: Role name (e.g., "ADMIN", "USER")

### Permissions Table

- `id`: Primary key (auto-generated)
- `name`: Permission name (e.g., "READ_USERS", "CREATE_USERS")

### Relationships

- Users ↔ Roles: Many-to-Many relationship
- Roles ↔ Permissions: Many-to-Many relationship

## Authentication and Authorization

### Authentication

The application uses Spring Security with form-based and HTTP Basic authentication. Passwords are stored using BCrypt hashing.

### Authorization

Authorization is implemented using:

1. **Role-based access**: Using `@PreAuthorize` annotations
2. **Permission-based access**: Checking specific permissions
3. **URL-based security**: Configured in `SecurityConfig.java`

## API Endpoints

### Admin Endpoints

- `GET /admin/users`: List all users (requires READ_USERS permission)
- `POST /admin/users`: Create a new user (requires CREATE_USERS permission)

### Public Endpoints

- All endpoints under `/public/**` are accessible without authentication

## Data Model

### User Entity

```java
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username;
    private String password;
    @ManyToMany(fetch = FetchType.EAGER)
    private Set<Role> roles = new HashSet<>();
    // Getters and setters
}
```

### Role Entity

```java
@Entity
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    @ManyToMany(fetch = FetchType.EAGER)
    private Set<Permission> permissions = new HashSet<>();
    // Getters and setters
}
```

### Permission Entity

```java
@Entity
public class Permission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    // Getters and setters
}
```

## Security Configuration

The security configuration is defined in `SecurityConfig.java`:

```java
@Bean
SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
        .csrf(AbstractHttpConfigurer::disable)
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/admin/**").hasRole("ADMIN")
            .requestMatchers("/manager/**").hasAnyRole("ADMIN", "MANAGER")
            .requestMatchers("/user/**").hasAnyRole("USER", "ADMIN")
            .requestMatchers("/public/**").permitAll()
            .anyRequest().authenticated()
        )
        .formLogin(Customizer.withDefaults())
        .httpBasic(Customizer.withDefaults());
    return http.build();
}
```

## Usage Examples

### Accessing Protected Endpoints

1. **Admin User**:
   - Username: `admin`
   - Password: `admin123`
   - Can access all endpoints

2. **Regular User**:
   - Username: `user`
   - Password: `user123`
   - Can only access endpoints that require READ_USERS permission

### Testing with cURL

```bash
# Login as admin
curl -u admin:admin123 http://localhost:8080/admin/users

# Login as regular user
curl -u user:user123 http://localhost:8080/admin/users
```

## Extending the Application

### Adding New Roles

1. Create a new role in the database
2. Assign appropriate permissions to the role
3. Update security configuration if needed

### Adding New Permissions

1. Add a new permission to the database
2. Assign the permission to appropriate roles
3. Use the permission in `@PreAuthorize` annotations

### Adding New Endpoints

1. Create a new controller class
2. Define the endpoints with appropriate security annotations
3. Implement the business logic

## Troubleshooting

### Common Issues

1. **Database not initialized**: Ensure DataLoader is running properly
2. **Authentication failures**: Check username/password combinations
3. **Permission denied**: Verify user roles and permissions

### Debugging Tips

- Check application logs for errors
- Use H2 console (if enabled) to inspect database contents
- Verify security configuration
