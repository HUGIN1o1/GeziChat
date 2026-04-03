package com.gezicoding.realtimecommunicationservice.constant;

import lombok.Getter;

@Getter
public enum ConfigEnum {

    // JWT密钥 (至少32字符用于HS256算法)
    JWT_SECRET_KEY("tokenSecretKeyH", "HUGINRVENinifintechatiusb109274byy1ssfgsryssrtstsdfgsregsrgsdfgsfgsgrsUGINteachAlllMontyiuabsdfbasdfasdfafdadfaHUGINRVENinifintechatiusb109274byy1ssfgsryssrtstsdfgsrHUGINRVENinifintechatiusb109274byy1ssfgsryssrtstsdfgsrg!!");

    private final String text;
    private final String value;

    ConfigEnum(String text, String value) {
        this.text = text;
        this.value = value;
    }
}
