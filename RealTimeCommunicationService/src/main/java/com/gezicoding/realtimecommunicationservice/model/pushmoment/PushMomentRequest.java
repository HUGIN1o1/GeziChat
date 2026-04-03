package com.gezicoding.realtimecommunicationservice.model.pushmoment;

import java.util.List;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class PushMomentRequest {
    private List<Long> receiveUserIds;
    private Integer noticeType;
    private String avatar;
    private Integer total;
}
