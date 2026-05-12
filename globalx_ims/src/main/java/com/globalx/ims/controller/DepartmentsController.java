package com.globalx.ims.controller;

import com.globalx.ims.model.Departments;
import com.globalx.ims.service.DepartmentsService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/departments")
@CrossOrigin
public class DepartmentsController {
    private final DepartmentsService service;
    public DepartmentsController(DepartmentsService service) {
        this.service = service;
    }

    // ADD DEPARTMENT API
    @PostMapping
    public String addDepartment(@RequestBody Departments d){
        service.addDepartment(d);
        return "Department added successfully";
    }

    // GET LIST DEPARTMENT API
    @GetMapping
    public List<Departments> getAllDepartments(){
        return service.getAllDepartments();
    }

    // UPDATE DEPARTMENT API
    @PutMapping
    public String updateDepartment(@RequestBody Departments d) {
        service.updateDepartment(d);
        return "Department updated successfully";
    }

    // DELETE DEPARTMENT API
    @DeleteMapping("/{id}")
    public String deleteDepartment(@PathVariable int id) {
        service.deleteDepartment(id);
        return "Department deleted successfully";
    }

    // USER COUNT BY DEPARTMENT API (for chart)
    @GetMapping("/department-count")
    public List<Map<String, Object>> getDepartmentUserCount() {
        return service.getUserCountByDepartment();
    }
}
