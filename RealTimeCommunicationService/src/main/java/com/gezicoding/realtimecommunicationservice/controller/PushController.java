package com.gezicoding.realtimecommunicationservice.controller;

import com.gezicoding.realtimecommunicationservice.common.Result;
import com.gezicoding.realtimecommunicationservice.model.pushmoment.FriendApplicationNotification;
import com.gezicoding.realtimecommunicationservice.model.pushmoment.NewGroupSessionNotification;
import com.gezicoding.realtimecommunicationservice.model.pushmoment.NewSessionNotification;
import com.gezicoding.realtimecommunicationservice.model.pushmoment.PushMomentRequest;
import com.gezicoding.realtimecommunicationservice.service.impl.NettyMessageService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/message/push")
public class PushController {

    @Autowired
    private NettyMessageService nettyMessageService;

    @PostMapping("/moment")
    public Result<?> receiveNoticeMoment(@RequestBody PushMomentRequest request){
        nettyMessageService.sendNoticeMoment(request);
        return Result.Ok(null);
    }

    @PostMapping("/friendApplication/{userId}")
    public Result<?> pushFriendApplication(
            @PathVariable("userId") String userId,
            @RequestBody FriendApplicationNotification notification) {
        nettyMessageService.sendFriendApplicationNotification(notification, userId);

        return Result.Ok("Friend application notification pushed.");
    }


    @PostMapping("/newSession/{userId}")
    public Result pushNewSession(
            @PathVariable("userId") String userId,
            @RequestBody NewSessionNotification notification
    ) {
        nettyMessageService.sendNewSessionNotification(notification, userId);
        return Result.Ok("New session notification pushed.");
    }

    @PostMapping("/newGroupSession/{userId}")
    public Result pushNewGroupSession(
            @PathVariable("userId") String userId,
            @RequestBody NewGroupSessionNotification notification
    ) {
        nettyMessageService.sendNewGroupSessionNotification(notification, userId);
        return Result.Ok("New Group session notification pushed.");
    }

}
