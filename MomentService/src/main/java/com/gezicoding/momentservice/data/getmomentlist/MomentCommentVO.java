package com.gezicoding.momentservice.data.getmomentlist;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

@Data
@Accessors(chain = true)
public class MomentCommentVO{
    private Long commentId;

    private Long momentId;

    private Long userId;

    private String userName;

    private Long parentCommentId;

    private String comment;

    private Date createTime;

    private Date updateTime;
}
