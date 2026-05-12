package com.globalx.ims.model;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class LoginResponse {
    private int userId;
    private String name;
    private String role;
    private int departmentId;
}
