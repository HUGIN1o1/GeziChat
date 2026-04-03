package com.gezicoding.authenservice.data.common.FileUpDown;

import lombok.Data;
import lombok.experimental.Accessors;


/**
 * @description: 上传请求，包含了文件名
 * @author: hugin1_1
 */
@Data
@Accessors(chain = true)
public class UploadRequest {
    
    private String fileName;
}
