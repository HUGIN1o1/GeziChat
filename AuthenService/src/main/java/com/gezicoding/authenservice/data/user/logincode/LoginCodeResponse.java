package com.gezicoding.authenservice.data.user.logincode;

import lombok.Data;

@Data
public class LoginCodeResponse {
    
    private String userId;
    private String userName;
    private String avatar;
    private String signature;
    private Integer gender;
    private Integer status;
    private String token;
}
