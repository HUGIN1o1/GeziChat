package com.gezicoding.messageservice.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gezicoding.messageservice.model.RedPacketReceive;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface RedPacketReceiveMapper extends BaseMapper<RedPacketReceive> {
    /**
     * 根据红包ID查询领取记录
     *
     * @param redPacketId 红包ID
     * @param pageNum     页码（或偏移量）
     * @param pageSize    每页大小
     * @return 红包领取记录列表
     */
    List<RedPacketReceive> selectByRedPacketId(@Param("redPacketId") Long redPacketId,
            @Param("pageNum") Integer pageNum,
            @Param("pageSize") Integer pageSize);
}
