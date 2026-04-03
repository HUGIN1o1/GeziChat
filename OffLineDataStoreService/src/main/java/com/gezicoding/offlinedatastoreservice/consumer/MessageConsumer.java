package com.gezicoding.offlinedatastoreservice.consumer;

import com.gezicoding.offlinedatastoreservice.constants.kafka.KafkaConstants;
import com.gezicoding.offlinedatastoreservice.service.MessageService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;


@Service
@RequiredArgsConstructor
@Slf4j
public class MessageConsumer {
    @Autowired
    private MessageService messageService;

    @KafkaListener(topics = KafkaConstants.KAFKA_TOPIC, groupId = KafkaConstants.KAFKA_GROUP_ID)
    public void listen(String message){
        log.info("接收到消息: {}", message);
        messageService.saveOfflineMessage(message);
    }
}
