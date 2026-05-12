package com.globalx.ims.repository;

import com.globalx.ims.model.Roles;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import javax.management.relation.Role;
import java.util.List;

@Repository
public class RolesRepository {

    private final JdbcTemplate jdbcTemplate;
    public RolesRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // ADD ROLE (DB)
    public void save(Roles r){
        String sql = "INSERT INTO roles (role_name) VALUES (?)";
        jdbcTemplate.update(sql,r.getRoleName());
    }

    // GET LIST OF ROLES (DB)
    public List<Roles> findAll(){
        String sql = "SELECT * FROM roles";

        return jdbcTemplate.query(sql,(rs,i)->{
            Roles r = new Roles();
            r.setRoleId(rs.getInt("role_id"));
            r.setRoleName(rs.getString("role_name"));
            return r;
        });
    }
}
