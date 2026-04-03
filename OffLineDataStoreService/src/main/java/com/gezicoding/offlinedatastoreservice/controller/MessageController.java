package com.gezicoding.offlinedatastoreservice.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

import com.gezicoding.offlinedatastoreservice.common.Result;
import com.gezicoding.offlinedatastoreservice.data.offlinemessage.OfflineMessageRequest;
import com.gezicoding.offlinedatastoreservice.data.offlinemessage.OfflineMessageResponse;
import com.gezicoding.offlinedatastoreservice.service.MessageService;

import lombok.extern.slf4j.Slf4j;

@RestController
@Slf4j
@RequestMapping("/api/v1/offline")
public class MessageController {

    @Autowired
    private MessageService messageService;

    @GetMapping("/message")
    public Result<OfflineMessageResponse> getOfflineMessage(@Valid OfflineMessageRequest request) {
        OfflineMessageResponse offlineMessageResponse = messageService.getOfflineMessage(request);

        return Result.ok(offlineMessageResponse);
    }
}
