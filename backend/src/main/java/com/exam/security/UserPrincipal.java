package com.exam.security;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserPrincipal implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private Long userId;
    private String username;
    private Integer role;
    
    public boolean isAdmin() {
        return role != null && role == 1;
    }
    
    public boolean isTeacher() {
        return role != null && (role == 1 || role == 2);
    }
    
    public boolean isStudent() {
        return role != null && role == 3;
    }
}
