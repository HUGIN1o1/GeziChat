package com.gezicoding.offlinedatastoreservice.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gezicoding.offlinedatastoreservice.mapper.SessionMapper;
import com.gezicoding.offlinedatastoreservice.model.Session;
import com.gezicoding.offlinedatastoreservice.service.SessionService;
import org.springframework.stereotype.Service;

@Service
public class SessionServiceImpl extends ServiceImpl<SessionMapper, Session> implements SessionService {
}
