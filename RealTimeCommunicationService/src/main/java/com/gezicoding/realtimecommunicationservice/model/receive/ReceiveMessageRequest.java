package com.gezicoding.realtimecommunicationservice.model.receive;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Data
@Accessors(chain = true)
public class ReceiveMessageRequest {

    @NotNull(message = "接收用户ID列表不能为空")
    @Size(min = 1, message = "接收用户ID列表应处于1-100之间")
    private List<Long> receiveUserIds;


    @NotEmpty(message = "发送用户ID不能为空")
    private String sendUserId;

    private String sessionId;

    private String avatar;

    private String userName;

    @NotNull(message = "消息类型不能为空")
    private Integer type;

    private String messageId;

    private Integer sessionType;

    private String sessionName;

    private String sessionAvatar;

    private String createdAt;

    private Object body;
}
