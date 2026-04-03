package com.gezicoding.momentservice.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gezicoding.momentservice.data.deletelikemoment.DeleteLikeRequest;
import com.gezicoding.momentservice.data.deletelikemoment.DeleteLikeResponse;
import com.gezicoding.momentservice.data.likemoment.CreateLikeRequest;
import com.gezicoding.momentservice.data.likemoment.CreateLikeResponse;
import com.gezicoding.momentservice.model.MomentLike;

/**
 * 朋友圈点赞服务
 */
public interface MomentLikeService extends IService<MomentLike> {

    /**
     * 创建点赞
     *
     * @param momentId 朋友圈ID
     * @param userId 点赞用户ID
     * @return 创建的点赞ID
     */
    Long createLike(Long momentId, Long userId);

    CreateLikeResponse likeMomentResponse(Long momentId, CreateLikeRequest request) throws Exception;

    DeleteLikeResponse deleteLikeMoment(DeleteLikeRequest request);
}
