package com.gezicoding.momentservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gezicoding.momentservice.model.MomentComment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface MomentCommentMapper extends BaseMapper<MomentComment> {

    /**
     * 统计某条朋友圈下未删除的评论数量
     */
    Long countByMomentId(@Param("momentId") Long momentId);
}
