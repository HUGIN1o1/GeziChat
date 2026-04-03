package com.gezicoding.realtimecommunicationservice.service;

import com.gezicoding.realtimecommunicationservice.model.receive.ReceiveMessageRequest;
import com.gezicoding.realtimecommunicationservice.model.receive.ReceiveMessageResponse;



public interface RcvMsgService {
    
    ReceiveMessageResponse receiveMessage(ReceiveMessageRequest request);
}
