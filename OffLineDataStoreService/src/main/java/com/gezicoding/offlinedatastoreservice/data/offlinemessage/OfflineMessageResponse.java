package com.gezicoding.offlinedatastoreservice.data.offlinemessage;

import java.util.List;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @description: 离线消息响应, 该用户离线的消息
 * @author：hugin1_1邮箱：hugin1_1@sina.com
 */
@Data
@Accessors(chain = true)
public class OfflineMessageResponse {

    private List<OfflineMessage> offlineMessages;
}