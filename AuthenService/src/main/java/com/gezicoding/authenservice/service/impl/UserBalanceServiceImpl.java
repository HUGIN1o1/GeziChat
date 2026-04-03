package com.gezicoding.authenservice.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gezicoding.authenservice.mapper.UserBalanceMapper;
import com.gezicoding.authenservice.model.UserBalance;
import com.gezicoding.authenservice.service.UserBalanceService;
import org.springframework.stereotype.Service;

/**
* @author hugin
* @description 针对表【user_balance(用户余额表)】的数据库操作Service实现
* @createDate 2026-01-22 01:34:02
*/
@Service
public class UserBalanceServiceImpl extends ServiceImpl<UserBalanceMapper, UserBalance>
    implements UserBalanceService {

}




