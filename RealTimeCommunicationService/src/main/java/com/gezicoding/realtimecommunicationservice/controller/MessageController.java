package com.gezicoding.realtimecommunicationservice.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import javax.validation.Valid;

import com.gezicoding.realtimecommunicationservice.common.Result;
import com.gezicoding.realtimecommunicationservice.model.receive.ReceiveMessageRequest;
import com.gezicoding.realtimecommunicationservice.model.receive.ReceiveMessageResponse;
import com.gezicoding.realtimecommunicationservice.service.RcvMsgService;

@RestController
@RequestMapping("/api/v1/message")
@Slf4j
@RequiredArgsConstructor
public class MessageController {
    
    @Autowired
    private RcvMsgService rcvMsgService;

    @PostMapping("/user")
    public Result<ReceiveMessageResponse> receiveMessage(@Valid @RequestBody ReceiveMessageRequest request) {
        ReceiveMessageResponse response = rcvMsgService.receiveMessage(request);
        return Result.Ok(response);
    }
}
