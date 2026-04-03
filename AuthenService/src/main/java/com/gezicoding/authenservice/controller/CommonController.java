package com.gezicoding.authenservice.controller;

import com.gezicoding.authenservice.common.Result;
import com.gezicoding.authenservice.data.common.FileUpDown.UploadRequest;
import com.gezicoding.authenservice.data.common.FileUpDown.UploadResponse;
import com.gezicoding.authenservice.data.common.sms.SMSRequest;
import com.gezicoding.authenservice.data.common.sms.SMSResponse;
import com.gezicoding.authenservice.service.CommonService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.mail.EmailException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @description: Common Controller控制common action
 * @author：戈梓闻 邮箱：hugin1_1@sina.com
 * @date: 2026/1/18
 */
@RestController
@Slf4j
@RequestMapping("/api/v1/user/common")
public class CommonController {
    @Autowired
    private CommonService commonService;

    @GetMapping("/sms")
    public Result<SMSResponse> sendMessage(@RequestBody SMSRequest request) throws EmailException {
        SMSResponse response = commonService.sendSms(request);
        return Result.Ok(response);
    }

    @GetMapping("/uploadurl")
    public Result<UploadResponse> getUploadUrl(@RequestBody UploadRequest uploadRequest) throws Exception {
        UploadResponse response = commonService.getFileUrl(uploadRequest);
        return Result.Ok(response);
    }


}
