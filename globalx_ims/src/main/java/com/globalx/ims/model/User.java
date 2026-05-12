package com.globalx.ims.model;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class User {

    private Integer userId;
    private String name;
    private String email;
    private String password;
    private Integer roleId;
    private Integer departmentId;
    private String status;

    private String roleName;
    private String departmentName;

}
