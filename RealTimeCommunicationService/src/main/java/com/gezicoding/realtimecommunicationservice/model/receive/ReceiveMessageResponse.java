package com.gezicoding.realtimecommunicationservice.model.receive;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class ReceiveMessageResponse {
    private Integer checkCode;

    public ReceiveMessageResponse() {
        this.checkCode = 0;
    }

    public ReceiveMessageResponse(Integer checkCode) {
        this.checkCode = checkCode;
    }
    public static ReceiveMessageResponse success() {
        return new ReceiveMessageResponse(0);
    }
    public static ReceiveMessageResponse error(Integer checkCode) {
        return new ReceiveMessageResponse(checkCode);
    }
}
