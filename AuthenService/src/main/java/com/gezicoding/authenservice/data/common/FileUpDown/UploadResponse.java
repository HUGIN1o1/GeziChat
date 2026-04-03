package com.gezicoding.authenservice.data.common.FileUpDown;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class UploadResponse {
    private String uploadUrl;
    private String downloadUrl;
}
