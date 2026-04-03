package com.gezicoding.offlinedatastoreservice.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gezicoding.offlinedatastoreservice.data.offlinemessage.OfflineMessageRequest;
import com.gezicoding.offlinedatastoreservice.data.offlinemessage.OfflineMessageResponse;
import com.gezicoding.offlinedatastoreservice.model.Message;

/**
 * @author GeziCoding
 * @description 消息服务
 * @see Message
 */
public interface MessageService extends IService<Message> {

    /**
     * 获取离线消息
     * @param request 请求参数
     * @return 离线消息响应
     */
    OfflineMessageResponse getOfflineMessage(OfflineMessageRequest request);

    /**
     * 离线存储消息
     * @param message 消息
     */
    void saveOfflineMessage(String message);
}
