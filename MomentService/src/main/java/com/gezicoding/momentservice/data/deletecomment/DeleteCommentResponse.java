package com.gezicoding.momentservice.data.deletecomment;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class DeleteCommentResponse {
    /**
     * 操作结果消息
     */
    private String message;
}
