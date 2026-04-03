package com.gezicoding.authenservice.data.common.sms;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @description:
 * @author：戈梓闻 邮箱：hugin1_1@sina.com
 * @date: 2026/1/18
 */
@Data
@Accessors(chain = true)
public class SMSRequest {
    private String phone;
    private String email;
}
