package com.globalx.ims.service;

import com.globalx.ims.model.User;
import com.globalx.ims.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.List;

@Service
public class UserService {
    private final UserRepository repo;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public UserService(UserRepository repo) {
        this.repo = repo;
    }

    // CREATE USER (BL)
    public void createUser(User user){
        // user ke plain password ko encrypted hash code me convert kare
        user.setPassword(encoder.encode(user.getPassword()));

        user.setStatus("ACTIVE");
        repo.save(user);
    }

    // GET LIST OF USERS (BL)
    public List<User> getAllUsers(){
        return repo.findAll();
    }

    // UPDATE
    public void updateUser(User user) {

        //  password logic
        if (user.getPassword() != null && !user.getPassword().isBlank()) {
            user.setPassword(encoder.encode(user.getPassword()));
            repo.updateWithPassword(user);
        } else {
            repo.updateWithoutPassword(user);
        }
    }

    // DELETE
    public void deleteUser(int id) {
        repo.delete(id);
    }

    // FIND USER BY EMAIL (BL)
    public User getUserByEmail(String email){
        return repo.findByEmail(email);
    }

    // UPDATE USER STATUS (BL) ACTIVE/INACTIVE
    public void updateUserStatus(int userId, String status){
        repo.updateUserStatus(userId,status);
    }

    // LOGIN USER BY EMAIL (BL)
    public User login(String email, String password) {
        User user = repo.findByEmail(email);
        if (user == null) return null;

        // login se pahele encrypted password ko verify kare
        if (encoder.matches(password, user.getPassword()) && "ACTIVE".equals(user.getStatus())) {
            user.setPassword(null); // if true hide password then send user
            return user;
        }
        return null;
    }
}
