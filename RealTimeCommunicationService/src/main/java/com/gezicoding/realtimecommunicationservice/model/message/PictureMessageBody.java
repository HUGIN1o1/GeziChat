package com.gezicoding.realtimecommunicationservice.model.message;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class PictureMessageBody {

    /**
     * 图片大小（KB）
     */
    private Integer size;

    /**
     * 图片url
     */
    private String url;

    /**
     * 
     */
    private String replyId;
}
