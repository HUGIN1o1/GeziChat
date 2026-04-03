package com.gezicoding.realtimecommunicationservice.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @description:
 * @author：HUGIN1_1 邮箱：hugin1_1@sina.com
 * @date: 2026/3/11
 */
@Data
@Accessors(chain = true)
@JsonPropertyOrder({"messageType", "data"})
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MessageDTO {
    private Integer messageType;
    private Object data;

    public MessageDTO() {
        
    }

    public MessageDTO(Integer messageType, Object data) {
        this.messageType = messageType;
        this.data = data;
    }
}
