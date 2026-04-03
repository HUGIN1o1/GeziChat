package com.gezicoding.authenservice.data.user.register;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @description:
 * @author：戈梓闻 邮箱：hugin1_1@sina.com
 * @date: 2026/1/17
 */
@Accessors(chain = true)
@Data
public class RegisterResponse {
    private String phone;
}
