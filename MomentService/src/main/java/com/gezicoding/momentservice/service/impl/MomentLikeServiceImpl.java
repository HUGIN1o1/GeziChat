package com.gezicoding.momentservice.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gezicoding.momentservice.constants.ConfigEnum;
import com.gezicoding.momentservice.constants.ErrorEnum;
import com.gezicoding.momentservice.constants.MomentConstants;
import com.gezicoding.momentservice.data.deletelikemoment.DeleteLikeRequest;
import com.gezicoding.momentservice.data.deletelikemoment.DeleteLikeResponse;
import com.gezicoding.momentservice.data.likemoment.CreateLikeRequest;
import com.gezicoding.momentservice.data.likemoment.CreateLikeResponse;
import com.gezicoding.momentservice.exception.DatabaseException;
import com.gezicoding.momentservice.exception.UserException;
import com.gezicoding.momentservice.mapper.MomentLikeMapper;
import com.gezicoding.momentservice.model.MomentLike;
import com.gezicoding.momentservice.service.MomentLikeService;
import com.gezicoding.momentservice.service.MomentNotificationService;
import com.gezicoding.momentservice.service.MomentService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cn.hutool.core.lang.Snowflake;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class MomentLikeServiceImpl extends ServiceImpl<MomentLikeMapper, MomentLike> implements MomentLikeService {

    @Autowired
    @Lazy
    private MomentService momentService;


    @Autowired
    private MomentNotificationService momentNotificationService;


    @Override
    public DeleteLikeResponse deleteLikeMoment(DeleteLikeRequest request) {
        QueryWrapper<MomentLike> queryWrapper = new QueryWrapper<>();

        queryWrapper.eq(MomentConstants.FIELD_MOMENT_ID, request.getMomentId())
                .eq(MomentConstants.FIELD_LIKE_ID, request.getLikeId())
                .eq(MomentConstants.FIELD_USER_ID, request.getUserId());

        MomentLike like = this.getOne(queryWrapper);
        if (like == null){
            log.error("删除点赞失败：找不到点赞记录，朋友圈ID: {}, 点赞ID: {}, 用户ID: {}", request.getMomentId(), request.getLikeId(), request.getUserId());

            throw new UserException(ErrorEnum.DELETE_Like_FAILED_MSG);
        }

        like.setIsDelete(MomentConstants.DELETED);
        like.setUpdateTime(new Date());

        boolean update = this.update(like, queryWrapper);
        if (!update){
            throw new DatabaseException(ErrorEnum.DATABASE_ERROR.getCode(), ErrorEnum.DATABASE_ERROR.getMessage());
        }

        return new DeleteLikeResponse().setMessage(MomentConstants.DELETE_LIKE_SUCCESS_MSG);
    }

    /**
     * 点赞朋友圈
     * @param momentId
     * @param userId
     * @return
     */
    @Override
    public CreateLikeResponse likeMomentResponse(Long momentId, CreateLikeRequest request) throws Exception {
        Long likeId = createLikeWithNotification(momentId, request.getUserId());

        CreateLikeResponse response = new CreateLikeResponse();
        response.setLikeId(likeId);

        return response;
    }



    /**
     * 创建点赞并发送通知
     * 
     * @param momentId
     * @param userId
     * @return
     * @throws Exception
     */
    @Transactional(rollbackFor = Exception.class)
    private Long createLikeWithNotification(Long momentId, Long userId) throws Exception {
        Long likeId = createLike(userId, momentId);

        Long ownerId = momentService.getMomentOwnerId(momentId);

        List<Long> receiveUserIds = new ArrayList<>();

        if (momentId != null && !ownerId.equals(userId)) {
            receiveUserIds.add(ownerId);
            momentNotificationService.sendInteractNotification(userId, momentId, receiveUserIds);
        }

        return likeId;
    }


    /**
     * 创建点赞
     * 
     * @param userId
     * @param momentId
     * @return
     */
    @Override
    public Long createLike(Long userId, Long momentId) {
        MomentLike like = createMomentLikeEntity(momentId, userId);

        // 保存到数据库
        this.save(like);

        log.debug("用户 {} 点赞朋友圈: {}, 点赞ID: {}", userId, momentId, like.getLikeId());

        return like.getLikeId();
    }


    /**
     * 创建朋友圈点赞实体类
     * @param momentId
     * @param userId
     * @return
     */
    private MomentLike createMomentLikeEntity(Long momentId, Long userId) {
        MomentLike momentLike = new MomentLike();
        Snowflake snowflake = new Snowflake(
                Integer.parseInt(ConfigEnum.WORKED_ID.getValue()), 
                Integer.parseInt(ConfigEnum.DATACENTER_ID.getValue()));
        momentLike.setMomentId(momentId)
            .setLikeId(snowflake.nextId())
            .setUserId(userId)
            .setIsDelete(MomentConstants.NOT_DELETED);
        return momentLike;
    }


}
