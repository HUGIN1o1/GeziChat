package com.gezicoding.authenservice.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gezicoding.authenservice.constant.OSSConstant;
import com.gezicoding.authenservice.constant.RegisterCommon;
import com.gezicoding.authenservice.constant.TimeOutEnum;
import com.gezicoding.authenservice.data.common.FileUpDown.UploadRequest;
import com.gezicoding.authenservice.data.common.FileUpDown.UploadResponse;
import com.gezicoding.authenservice.data.common.sms.SMSRequest;
import com.gezicoding.authenservice.data.common.sms.SMSResponse;
import com.gezicoding.authenservice.mapper.UserMapper;
import com.gezicoding.authenservice.model.User;
import com.gezicoding.authenservice.service.CommonService;
import com.gezicoding.authenservice.utils.EmailUtils;
import com.gezicoding.authenservice.utils.OSSUtils;
import com.gezicoding.authenservice.utils.RandomNumUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.mail.EmailException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * @description 实现CommonService
 * @author hugin 邮箱：hugin1_1@sina.com
 * @date 2026/1/18
 */
@Service
@Slf4j
public class CommonServiceImpl extends ServiceImpl<UserMapper, User>
        implements CommonService {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private OSSUtils ossUtils;

    @Override
    public SMSResponse sendSms(SMSRequest request) throws EmailException {
        String phone = request.getPhone();
        String codeNum = RandomNumUtils.getRandomNum();

        // 60秒过期的设置
        // ToDO 限流，控制验证码流量
        redisTemplate.opsForValue().set(RegisterCommon.REGISTER_CODE + phone, codeNum, TimeOutEnum.CODE_TIME_OUT.getTimeOut(), TimeUnit.SECONDS);
        // 发送短信服务 这里使用邮箱服务替代
        EmailUtils.sendEmailCode(request.getEmail(), codeNum);

        return new SMSResponse().setPhone(phone).setEmail(request.getEmail());
    }

    @Override
        public UploadResponse getFileUrl(UploadRequest request) throws Exception {
            String fileName = request.getFileName();
            String upUrl = ossUtils.uploadFile(OSSConstant.BUCKET_NAME, fileName, OSSConstant.PICTURE_EXPIRE_TIME);
            String downUrl = ossUtils.getFileUrl(OSSConstant.BUCKET_NAME, fileName);

            UploadResponse uploadResponse = new UploadResponse();
            uploadResponse.setUploadUrl(upUrl);
            uploadResponse.setDownloadUrl(downUrl);

            return uploadResponse;
        }

}
