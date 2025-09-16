package com.demo.microservice.contoller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.demo.microservice.dto.UserRequestDto;
import com.demo.microservice.dto.UserResponseDto;
import com.demo.microservice.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    //Create User
    //POST:http://localhost:8081/api/users
    @PostMapping
    public ResponseEntity<UserResponseDto> createUser(@Valid @RequestBody UserRequestDto userRequest) {
        logger.info("REST request to create user: {}", userRequest.getUsername());
        UserResponseDto createdUser = userService.createUser(userRequest);
        return new ResponseEntity<>(createdUser, HttpStatus.CREATED);
    }

    //Get User by ID
    //GET:http://localhost:8081/api/users/1
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDto> getUserById(@PathVariable Long id) {
        logger.info("REST request to get user with ID: {}", id);
        UserResponseDto user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    //Get User by Username
    //GET:http://localhost:8081/api/users/by-username?username=narayanareddy
    @GetMapping("/by-username")
    public ResponseEntity<UserResponseDto> getUserByUsername(@RequestParam String username) {
        logger.info("REST request to get user with username: {}", username);
        UserResponseDto user = userService.getUserByUsername(username);
        return ResponseEntity.ok(user);
    }

    //Get All Users (with optional pagination)
    //GET:http://localhost:8081/api/users  (OR)
    //GET:http://localhost:8081/api/users?page=0&size=4
    @GetMapping
    public ResponseEntity<List<UserResponseDto>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        logger.info("REST request to get all users with pagination: page={}, size={}", page, size);

        if (page == 0 && size == 10) {
            // return all users if default params
            List<UserResponseDto> users = userService.getAllUsers();
            return ResponseEntity.ok(users);
        } else {
            Pageable pageable = PageRequest.of(page, size);
            Page<UserResponseDto> userPage = userService.getUsersPaginated(pageable);
            return ResponseEntity.ok(userPage.getContent());
        }
    }

    //Update User
    //PUT:http://localhost:8081/api/users/4
    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDto> updateUser(@PathVariable Long id,
                                                      @Valid @RequestBody UserRequestDto userRequest) {
        logger.info("REST request to update user with ID: {}", id);
        UserResponseDto updatedUser = userService.updateUser(id, userRequest);
        return ResponseEntity.ok(updatedUser);
    }

    //Delete User
    //DELETE:http://localhost:8081/api/users/3
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        logger.info("REST request to delete user with ID: {}", id);
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    //Activate User
    //PATCH:http://localhost:8081/api/users/4/activate
    @PatchMapping("/{id}/activate")
    public ResponseEntity<UserResponseDto> activateUser(@PathVariable Long id) {
        logger.info("REST request to activate user with ID: {}", id);
        UserResponseDto user = userService.activateUser(id);
        return ResponseEntity.ok(user);
    }

    //Deactivate User
    //PATCH:http://localhost:8081/api/users/2/deactivate
    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<UserResponseDto> deactivateUser(@PathVariable Long id) {
        logger.info("REST request to deactivate user with ID: {}", id);
        UserResponseDto user = userService.deactivateUser(id);
        return ResponseEntity.ok(user);
    }

    //Health Check
    //GET:http://localhost:8081/api/users/health
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("User Service is running!");
    }
}
