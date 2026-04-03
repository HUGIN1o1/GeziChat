package com.gezicoding.messageservice.controller;

import com.gezicoding.messageservice.common.Result;
import com.gezicoding.messageservice.data.getRedPacket.RedPacketResponse;
import com.gezicoding.messageservice.data.receiveRedPacket.ReceiveRedPacketRequest;
import com.gezicoding.messageservice.data.receiveRedPacket.ReceiveRedPacketResponse;
import com.gezicoding.messageservice.data.sendRedPackage.SendRedPacketRequest;
import com.gezicoding.messageservice.data.sendRedPackage.SendRedPacketResponse;
import com.gezicoding.messageservice.service.GetRedPacketService;
import com.gezicoding.messageservice.service.RedPacketReceiveService;
import com.gezicoding.messageservice.service.RedPacketService;
import com.gezicoding.messageservice.utils.PreventDuplicateSubmit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.SneakyThrows;

@RestController
@RequestMapping("/api/v1/chat/redpack")
public class RedPackController {
    @Autowired
    private RedPacketService redPacketService;

    @Autowired
    private RedPacketReceiveService redPacketReceiveService;

    @Autowired
    private GetRedPacketService getRedPacketService;

    /**
     * 发送红包
     * 
     * @param request
     * @return
     */
    @SneakyThrows
    @PreventDuplicateSubmit(timeout = 5000)
    @PostMapping("/send")
    public Result<SendRedPacketResponse> sendRedPacket(@RequestBody SendRedPacketRequest request) {
        SendRedPacketResponse response = redPacketService.sendRedPacket(request);
        return Result.Ok(response);
    }

    /**
     * 领取红包
     * 
     * @param request
     * @return Result<ReceiveRedPacketResponse>
     */
    @SneakyThrows
    @PostMapping("/receive")
    public Result<ReceiveRedPacketResponse> receiveRedPacket(@RequestBody ReceiveRedPacketRequest request) {
        ReceiveRedPacketResponse response = redPacketReceiveService.receiveRedPacket(request.getUserId(),
                request.getRedPacketId());

        return Result.Ok(response);
    }

    /**
     * 获取红包详情
     * @param redPacketId
     * @param pageNum
     * @param pageSize
     * @return Result<RedPacketResponse>
     */
    @GetMapping("/{redPacketId}")
    public Result<RedPacketResponse> getRedPacket(@PathVariable Long redPacketId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        RedPacketResponse response = getRedPacketService.getRedPacketDetails(redPacketId, pageNum, pageSize);

        return Result.Ok(response);
    }

}
