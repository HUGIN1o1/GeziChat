package com.gezicoding.offlinedatastoreservice.data.offlinemessage;

import java.io.Serializable;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class OfflineMessageBody implements Serializable {
    private String content;

    private String createdAt;

    private String replyId;
}
