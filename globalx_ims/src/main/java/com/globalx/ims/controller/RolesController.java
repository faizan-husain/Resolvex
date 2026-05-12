package com.globalx.ims.controller;

import com.globalx.ims.model.Roles;
import com.globalx.ims.service.RolesService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/roles")
@CrossOrigin
public class RolesController {
    private final RolesService service;

    public RolesController(RolesService service) {
        this.service = service;
    }

    // ADD ROLE API
    @PostMapping
    public String addRole(@RequestBody Roles r)
    {
        service.addRole(r);
        return "Role added successfully";
    }

    // GET LIST OF ROLE API
    @GetMapping
    public List<Roles> getAllRoles(){
        return service.getAllRoles();
    }
}
