package com.globalx.ims.repository;

import com.globalx.ims.model.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class UserRepository {
    private final JdbcTemplate jdbcTemplate;
    public UserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // CREATE USER (DB)
    public void save(User u){
        String sql = """
                INSERT INTO users
                (name,email,password,role_id,department_id,status)
                VALUES (?,?,?,?,?,?)
                """;

        jdbcTemplate.update(sql,
                u.getName(),
                u.getEmail(),
                u.getPassword(),
                u.getRoleId(),
                u.getDepartmentId(),
                u.getStatus()
        );
    }

    // UPDATE WITH PASSWORD (DB)
    public void updateWithPassword(User u) {

        String sql = """
        UPDATE users
        SET name=?, email=?, password=?, role_id=?, department_id=?, status=?
        WHERE user_id=?
    """;

        jdbcTemplate.update(sql,
                u.getName(),
                u.getEmail(),
                u.getPassword(),
                u.getRoleId(),
                u.getDepartmentId(),
                u.getStatus(),
                u.getUserId()
        );
    }

    // UPDATE WITHOUT PASSWORD (DB)
    public void updateWithoutPassword(User u) {

        String sql = """
        UPDATE users
        SET name=?, email=?, role_id=?, department_id=?, status=?
        WHERE user_id=?
    """;

        jdbcTemplate.update(sql,
                u.getName(),
                u.getEmail(),
                u.getRoleId(),
                u.getDepartmentId(),
                u.getStatus(),
                u.getUserId()
        );
    }

    // DELETE USER (DB)
    public void delete(int id) {
        String sql = "DELETE FROM users WHERE user_id=?";
        jdbcTemplate.update(sql, id);
    }

    // GET LIST OF USERS (DB)
    public List<User> findAll() {

        String sql = """
    SELECT u.user_id, u.name, u.email, u.role_id, u.department_id, u.status,
           r.role_name, d.department_name
    FROM users u
    LEFT JOIN roles r ON u.role_id = r.role_id
    LEFT JOIN departments d ON u.department_id = d.department_id
    ORDER BY
        CASE
            WHEN u.status = 'ACTIVE' THEN 1
            ELSE 2
        END,
        u.name ASC
""";

        return jdbcTemplate.query(sql, (rs, i) -> {

            User u = new User();

            u.setUserId(rs.getInt("user_id"));
            u.setName(rs.getString("name"));
            u.setEmail(rs.getString("email"));
            u.setRoleId(rs.getInt("role_id"));
            u.setDepartmentId(rs.getInt("department_id"));
            u.setStatus(rs.getString("status"));

            //  THIS IS THE FIX
            u.setRoleName(rs.getString("role_name"));
            u.setDepartmentName(rs.getString("department_name"));

            return u;
        });
    }

    // FIND USER BY EMAIL (DB)
    public User findByEmail(String email) {
        String sql = "SELECT * FROM users WHERE email = ?";
        return jdbcTemplate.query(
                sql,
                (rs, i) -> {
                    User u = new User();
                    u.setUserId(rs.getInt("user_id"));
                    u.setName(rs.getString("name"));
                    u.setEmail(rs.getString("email"));
                    u.setPassword(rs.getString("password"));
                    u.setRoleId(rs.getInt("role_id"));
                    u.setDepartmentId(rs.getInt("department_id"));
                    u.setStatus(rs.getString("status"));
                    return u;
                },
                email
        ).stream().findFirst().orElse(null);
    }

    // UPDATE USER STATUS (DB) ACTIVE/INACTIVE
    public void updateUserStatus(int userId, String status){
        String sql = "UPDATE users SET status = ? WHERE user_id = ?";
        jdbcTemplate.update(sql,status,userId);
    }

    // FIND ROLE NAME BY USER ID (DB)
    public String findRoleNameByUserId(int userId) {

        String sql = """
        SELECT r.role_name
        FROM users u
        JOIN roles r ON u.role_id = r.role_id
        WHERE u.user_id = ?
    """;

        return jdbcTemplate.queryForObject(sql, String.class, userId);
    }



    // ### these are all email methods ###

    // RISK MANAGER
    public List<String> getRiskManagerEmails() {
        return jdbcTemplate.queryForList(
                """
                SELECT u.email 
                FROM users u 
                JOIN roles r ON u.role_id = r.role_id 
                WHERE r.role_name = 'RISK MANAGER'
                AND u.status = 'ACTIVE'
                """,
                String.class
        );
    }

    // ADMIN
    public List<String> getAdminEmails() {
        return jdbcTemplate.queryForList(
                """
                SELECT u.email 
                FROM users u 
                JOIN roles r ON u.role_id = r.role_id 
                WHERE r.role_name = 'ADMIN'
                AND u.status = 'ACTIVE'
                """,
                String.class
        );
    }

    // COMPLIANCE
    public List<String> getComplianceEmails() {
        return jdbcTemplate.queryForList(
                """
                SELECT u.email
                FROM users u
                JOIN roles r ON u.role_id = r.role_id
                WHERE r.role_name = 'COMPLIANCE'
                AND u.status = 'ACTIVE'
                """,
                String.class
        );
    }

    // SINGLE USER
    public String getEmailById(int userId) {
        return jdbcTemplate.queryForObject(
                """
                SELECT email
                FROM users
                WHERE user_id = ?
                AND status = 'ACTIVE'
                """,
                String.class,
                userId
        );
    }

    // REPORTER
    public String getReporterEmail(int incidentId) {
        return jdbcTemplate.queryForObject(
                """
                SELECT u.email
                FROM incident_master i
                JOIN users u ON i.reported_by = u.user_id
                WHERE i.incident_id = ?
                AND u.status = 'ACTIVE'
                """,
                String.class,
                incidentId
        );
    }

}
