package com.gezicoding.authenservice.service;


import com.gezicoding.authenservice.data.common.FileUpDown.UploadRequest;
import com.gezicoding.authenservice.data.common.FileUpDown.UploadResponse;
import com.gezicoding.authenservice.data.common.sms.SMSRequest;
import com.gezicoding.authenservice.data.common.sms.SMSResponse;

import org.apache.commons.mail.EmailException;

/**
 * @description: CommonService通用服务
 * @author：Hugin1_1 邮箱：hugin1_1@sina.com
 * @date: 2026/1/18
 */
public interface CommonService {
    /**
     * 发送消息请求
     * @param request
     * @return
     */
    SMSResponse sendSms(SMSRequest request) throws EmailException;


    UploadResponse getFileUrl(UploadRequest request) throws Exception;

}
