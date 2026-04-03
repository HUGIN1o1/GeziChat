package com.gezicoding.messageservice.controller;

import com.gezicoding.messageservice.common.Result;
import com.gezicoding.messageservice.data.sendMsg.SendMsgRequest;
import com.gezicoding.messageservice.data.sendMsg.SendMsgResponse;
import com.gezicoding.messageservice.feign.ContactServiceFeign;
import com.gezicoding.messageservice.service.MessageService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/chat")
public class SendMessageController {

    @Autowired
    private ContactServiceFeign contactServiceFeign;


    @Autowired
    private MessageService messageService;


    @GetMapping("/user")
    public Result<?> getUser() {
        Result<?> response = contactServiceFeign.getUser();
        return Result.Ok(response);
    }

    /**
     * 发送消息
     * @param request
     * @return
     * @throws Exception
     */
    @PostMapping("/session")
    public Result<SendMsgResponse> sendMsg(@RequestBody SendMsgRequest request) throws Exception {
        SendMsgResponse response = messageService.sendMessage(request);
        return Result.Ok(response);
    }

}
