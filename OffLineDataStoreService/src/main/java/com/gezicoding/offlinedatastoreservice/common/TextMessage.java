package com.gezicoding.offlinedatastoreservice.common;

import com.alibaba.fastjson.JSON;

import lombok.Data;

@Data
public class TextMessage extends MessageBody {
    private TextMessageBody body;

    public String toString() {
        return super.toString();
    }
}
