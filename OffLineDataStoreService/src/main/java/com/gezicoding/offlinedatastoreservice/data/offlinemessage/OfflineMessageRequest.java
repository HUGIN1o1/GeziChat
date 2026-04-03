package com.gezicoding.offlinedatastoreservice.data.offlinemessage;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class OfflineMessageRequest {
    @NotNull(message = "用户 ID 不能为空")
    private Long userId;

    @NotEmpty(message = "时间不能为空")
    private String time;
}