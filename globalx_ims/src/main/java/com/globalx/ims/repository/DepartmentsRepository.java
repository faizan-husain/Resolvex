package com.globalx.ims.repository;

import com.globalx.ims.model.Departments;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class DepartmentsRepository {

    private final JdbcTemplate jdbcTemplate;
    public DepartmentsRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // ADD DEPARTMENT (DB)
    public void save(Departments d){
        String sql = "INSERT INTO departments (department_name) VALUES (?)";
        jdbcTemplate.update(sql,d.getDepartmentName());
    }

    // GET LIST DEPARTMENT (DB)
    public List<Departments> findAll(){
        String sql = "SELECT * FROM departments";
        return jdbcTemplate.query(sql, (rs, i) -> {
            Departments d = new Departments();
            d.setDepartmentId(rs.getInt("department_id"));
            d.setDepartmentName(rs.getString("department_name"));
            return d;
        });
    }

    // UPDATE DEPARTMENT (DB)
    public void update(Departments d) {
        String sql = "UPDATE departments SET department_name=? WHERE department_id=?";
        jdbcTemplate.update(sql,
                d.getDepartmentName(),
                d.getDepartmentId()
        );
    }

    // DELETE DEPARTMENT (DB)
    public void delete(int id) {

        // check if used
        String checkSql = "SELECT COUNT(*) FROM users WHERE department_id=?";
        Integer count = jdbcTemplate.queryForObject(checkSql, Integer.class, id);

        if (count != null && count > 0) {
            throw new RuntimeException("Department is assigned to users, cannot delete");
        }

        String sql = "DELETE FROM departments WHERE department_id=?";
        jdbcTemplate.update(sql, id);
    }

    // USER COUNT BY DEPARTMETNS (DB)
    public List<Map<String, Object>> getUserCountByDepartment() {

        String sql = """
        SELECT d.department_name, COUNT(u.user_id) AS user_count
        FROM departments d
        LEFT JOIN users u ON d.department_id = u.department_id
        GROUP BY d.department_name
    """;

        return jdbcTemplate.queryForList(sql);
    }
}
