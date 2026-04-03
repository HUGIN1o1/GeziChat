package com.gezicoding.authenservice.utils;

import org.apache.commons.mail.EmailException;
import org.apache.commons.mail.SimpleEmail;

/**
 * @description: 完成邮件发送类
 * @author：戈梓闻 邮箱：hugin1_1@sina.com
 * @date: 2026/1/22
 */
public class EmailUtils {

    public static void sendEmailCode(String targetEmail, String authCode) throws EmailException {

            // 设置TLS协议
            System.setProperty("mail.smtp.ssl.protocols", "TLSv1.2");
            // 创建邮箱对象
            SimpleEmail mail = new SimpleEmail();
            // 设置发送邮件的服务器
            mail.setHostName("smtp.qq.com");
            // "你的邮箱号"+ "上文开启SMTP获得的授权码"
            mail.setAuthentication("1224242657@qq.com", "dugvotcqptajgdba");
            // 发送邮件 "你的邮箱号"+"发送时用的昵称"
            mail.setFrom("1224242657@qq.com", "HuGin");
            // 使用安全链接
            mail.setSSLOnConnect(true);
            // 接收用户的邮箱
            mail.addTo(targetEmail);
            // 邮件的主题(标题)
            mail.setSubject("注册验证码");
            // 邮件的内容
            mail.setMsg("您的验证码为:" + authCode+"(一分钟内有效)");
            // 发送
            mail.send();
    }
}
