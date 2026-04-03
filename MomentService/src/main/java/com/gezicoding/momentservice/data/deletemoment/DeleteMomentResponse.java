package com.gezicoding.momentservice.data.deletemoment;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class DeleteMomentResponse {
    /**
     * 操作结果消息
     */
    private String message;
}