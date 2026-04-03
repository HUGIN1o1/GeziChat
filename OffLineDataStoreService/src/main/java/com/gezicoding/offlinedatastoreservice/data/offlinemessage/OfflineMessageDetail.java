package com.gezicoding.offlinedatastoreservice.data.offlinemessage;

import java.io.Serializable;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class OfflineMessageDetail implements Serializable {

    private String avatar;

    private OfflineMessageBody offlineMessageBody;

    private Integer type;

    private String userName;

    private String sendUserId;

    private String messageId;
}