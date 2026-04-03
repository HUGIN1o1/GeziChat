package com.gezicoding.messageservice.service;

import com.gezicoding.messageservice.data.sendMsg.SendMsgRequest;
import com.gezicoding.messageservice.data.sendMsg.SendMsgResponse;

import org.springframework.stereotype.Service;


@Service
public interface MessageService {
    SendMsgResponse sendMessage(SendMsgRequest request);
}
