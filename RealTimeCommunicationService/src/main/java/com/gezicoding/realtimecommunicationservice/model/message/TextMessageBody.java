package com.gezicoding.realtimecommunicationservice.model.message;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class TextMessageBody {

    /**
     * 消息内容
     */
    private String content;

    /**
     * 回复ID
     */
    private String replyId;
}
