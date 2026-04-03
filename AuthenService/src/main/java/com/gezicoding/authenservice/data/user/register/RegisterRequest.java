package com.gezicoding.authenservice.data.user.register;

import lombok.Data;

/**
 * @description:
 * @author：戈梓闻 邮箱：hugin1_1@sina.com
 * @date: 2026/1/17
 */
@Data
public class RegisterRequest {

    private String phone;
    private String password;
    private String code;
}
