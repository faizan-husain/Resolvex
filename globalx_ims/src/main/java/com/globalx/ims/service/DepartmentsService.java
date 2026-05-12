package com.globalx.ims.service;

import com.globalx.ims.model.Departments;
import com.globalx.ims.repository.DepartmentsRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class DepartmentsService {
    private final DepartmentsRepository repo;
    public DepartmentsService(DepartmentsRepository repo) {
        this.repo = repo;
    }

    // ADD DEPARTMENT (BL)
    public void addDepartment(Departments d){
        repo.save(d);
    }
    // GET LIST DEPARTMENT (BL)
    public List<Departments> getAllDepartments(){
        return repo.findAll();
    }

    // UPDATE DEPARTMENT (BL)
    public void updateDepartment(Departments d) {
        repo.update(d);
    }

    // DELETE DEPARTMENT (BL)
    public void deleteDepartment(int id) {
        repo.delete(id);
    }

    // USER COUNT BY DEPARTMENT (BL)
    public List<Map<String, Object>> getUserCountByDepartment() {
        return repo.getUserCountByDepartment();
    }
}
