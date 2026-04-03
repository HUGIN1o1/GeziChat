package com.gezicoding.momentservice.data.createmoment;

import java.util.List;

import javax.validation.constraints.NotEmpty;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class CreateMomentRequest {

    @NotEmpty(message = "朋友圈内容不能为空")
    private String userId;

    private String text;
    
    private List<String> mediaUrls;
}
