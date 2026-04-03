package com.gezicoding.messageservice.constant;

import org.apache.commons.lang3.ObjectUtils;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public enum ConfigEnum {

    /** 运行时从环境变量 ALIYUN_ACCESS_KEY_ID 读取，勿在仓库中写明文 */
    SMS_ACCESS_KEY_ID("smsAccessKeyId", ""),
    /** 运行时从环境变量 ALIYUN_ACCESS_KEY_SECRET 读取 */
    SMS_ACCESS_KEY_SECRET("smsAccessKeySecret", ""),
    SMS_SIG_NAME("smsSigName","Zzw"),
    SMS_TEMPLATE_CODE("smsTemplateCode","SMS_468395208"),
    /** 运行时从环境变量 MESSAGE_TOKEN_SECRET_KEY 读取（若业务使用） */
    TOKEN_SECRET_KEY("tokenSecretKey", ""),
    PASSWORD_SALT("passwordSalt","goat"),
    WX_STATE("wxState","goat"),
    WORKED_ID("workedId","1"),
    DATACENTER_ID("DATACENTER_ID","1"),
    IMAGE_URI("imageUri","http://47.113.96.105/img/avatar/"),
    MEDIA_TYPE("mediaType","application/json; charset=utf-8"),
    MSG_URL("msgUrl","/api/v1/message/user/"), //RealTimeCommunicationService服务推送接口
    KAFKA_TOPICS("kafkaTopics","gezi-word-message"),
    HTTP_CONFIG("httpConfig","application/json; charset=utf-8"),
    IMAGE_PATH("imagePath", "/home/img/avatar/");

    private final String text;

    private final String value;

    ConfigEnum(String text, String value) {
        this.text = text;
        this.value = value;
    }


    public static List<String> getValues() {
          return Arrays.stream(ConfigEnum.values()).map(ConfigEnum::getValue).collect(Collectors.toList());
    }


    public static ConfigEnum getEnumByValue(String value) {
        if (ObjectUtils.isEmpty(value)) {
            return null;
        }
        for (ConfigEnum anEnum : ConfigEnum.values()) {
            if (anEnum.getValue().equals(value)) {
                return anEnum;
            }

        }
        return null;
    }
    public String getText() {
        return text;
    }


    public String getValue() {
        switch (this) {
            case SMS_ACCESS_KEY_ID:
                return firstNonBlank(System.getenv("ALIYUN_ACCESS_KEY_ID"), value);
            case SMS_ACCESS_KEY_SECRET:
                return firstNonBlank(System.getenv("ALIYUN_ACCESS_KEY_SECRET"), value);
            case TOKEN_SECRET_KEY:
                return firstNonBlank(System.getenv("MESSAGE_TOKEN_SECRET_KEY"), value);
            default:
                return value;
        }
    }

    private static String firstNonBlank(String env, String fallback) {
        if (env != null && !env.isBlank()) {
            return env;
        }
        return fallback != null ? fallback : "";
    }


}
