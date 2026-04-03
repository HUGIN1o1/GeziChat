package com.gezicoding.momentservice.data.createmoment;

import java.util.List;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class MomentRTCVO {
    private List<Long> receiveUserIds;
    private Integer noticeType;
    private String avatar;
    private Integer total;
}

