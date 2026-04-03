package com.gezicoding.realtimecommunicationservice.service.impl;

import com.gezicoding.realtimecommunicationservice.model.receive.ReceiveMessageRequest;
import com.gezicoding.realtimecommunicationservice.model.receive.ReceiveMessageResponse;
import com.gezicoding.realtimecommunicationservice.service.RcvMsgService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service
public class RcvMsgServiceImpl implements RcvMsgService{
    @Autowired
    private NettyMessageService nettyMessageService;

    @Override
    public ReceiveMessageResponse receiveMessage(ReceiveMessageRequest request) {
        nettyMessageService.sendMessageToUser(request);
        return new ReceiveMessageResponse();
    }
}
