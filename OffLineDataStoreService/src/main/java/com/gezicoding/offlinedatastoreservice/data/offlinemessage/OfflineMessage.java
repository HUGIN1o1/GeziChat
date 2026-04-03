package com.gezicoding.offlinedatastoreservice.data.offlinemessage;

import java.io.Serializable;
import java.util.List;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @description: 离线消息
 * @author：hugin1_1 邮箱：hugin1_1@sina.com
 */
@Data
@Accessors(chain = true)
public class OfflineMessage implements Serializable {
    private Long total;

    private String sessionId;

    private String sessionName;

    private String sessionAvatar;

    private Integer sessionType;

    private List<OfflineMessageDetail> offlineMessageDetails;
}