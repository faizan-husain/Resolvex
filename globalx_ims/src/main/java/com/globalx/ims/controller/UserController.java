package com.globalx.ims.controller;

import com.globalx.ims.model.LoginResponse;
import com.globalx.ims.model.User;
import com.globalx.ims.repository.UserRepository;
import com.globalx.ims.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class UserController {

    private final UserService service;
    private final UserRepository userRepository;
    public UserController(UserService service, UserRepository userRepository) {
        this.service = service;
        this.userRepository = userRepository;
    }

    // CREATE USER API
    @PostMapping("/users")
    public String createUser(@RequestBody User user){
        service.createUser(user);
        return "User created";
    }

    // GET LIST OF USERS API
    @GetMapping("/users")
    public List<User> getAllUsers(){
        return service.getAllUsers();
    }

    // UPDATE
    @PutMapping("/users")
    public String updateUser(@RequestBody User user) {
        service.updateUser(user);
        return "User updated successfully";
    }

    // DELETE
    @DeleteMapping("/users/{id}")
    public String deleteUser(@PathVariable int id) {
        service.deleteUser(id);
        return "User deleted successfully";
    }

    // UPDATE USER STATUS API (ACTIVE/INACTIVE)
    @PutMapping("/users/{id}/status")
    public String updateUserStatus(@PathVariable("id") int id, @RequestParam String status){
        service.updateUserStatus(id,status);
        return "User status updated";
    }


    // LOGIN API
    @PostMapping("/auth/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> req) {

        User user = service.login(
                req.get("email"),
                req.get("password")
        );

        if (user != null) {

            String roleName = userRepository
                    .findRoleNameByUserId(user.getUserId());

            LoginResponse res = new LoginResponse();
            res.setUserId(user.getUserId());
            res.setName(user.getName());
            res.setRole(roleName);
            res.setDepartmentId(user.getDepartmentId());

            return ResponseEntity.ok(res);
        }

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Invalid credentials"));
    }


}
