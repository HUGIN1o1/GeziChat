package com.gezicoding.authenservice.data.user.logincode;

import javax.validation.constraints.NotEmpty;

import org.hibernate.validator.constraints.Length;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class LoginCodeRequest {

    /**
     * 手机
     */
    @NotEmpty(message = "手机号不能为空")
    @Length(min = 11, max = 11, message = "手机号长度为11")
    private String phone;


    /**
     * 验证码
     */
    @NotEmpty(message = "验证码不为空")
    private String code;
}
