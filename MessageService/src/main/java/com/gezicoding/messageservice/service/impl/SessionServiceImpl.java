package com.gezicoding.messageservice.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gezicoding.messageservice.mapper.SessionMapper;
import com.gezicoding.messageservice.model.Session;
import com.gezicoding.messageservice.service.SessionService;

import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;


@Service
@Slf4j
public class SessionServiceImpl extends ServiceImpl<SessionMapper, Session> implements SessionService {

}
