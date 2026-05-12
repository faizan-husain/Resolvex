package com.globalx.ims.service;

import com.globalx.ims.model.Roles;
import com.globalx.ims.repository.RolesRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RolesService {
    private final RolesRepository repo;
    public RolesService(RolesRepository repo) {
        this.repo = repo;
    }

    // ADD ROLE (BL)
    public void addRole(Roles r){
        repo.save(r);
    }

    // GET LIST OF ROLES (BL)
    public List<Roles> getAllRoles(){
        return repo.findAll();
    }
}
