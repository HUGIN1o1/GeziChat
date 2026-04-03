package com.gezicoding.momentservice.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gezicoding.momentservice.constants.ConfigEnum;
import com.gezicoding.momentservice.constants.ErrorEnum;
import com.gezicoding.momentservice.constants.MomentConstants;
import com.gezicoding.momentservice.data.createmoment.CreateMomentRequest;
import com.gezicoding.momentservice.data.createmoment.CreateMomentResponse;
import com.gezicoding.momentservice.data.deletemoment.DeleteMomentRequest;
import com.gezicoding.momentservice.data.deletemoment.DeleteMomentResponse;
import com.gezicoding.momentservice.data.getmomentlist.GetMomentListRequest;
import com.gezicoding.momentservice.data.getmomentlist.GetMomentListResponse;
import com.gezicoding.momentservice.data.getmomentlist.MomentCommentVO;
import com.gezicoding.momentservice.data.getmomentlist.MomentLikeVO;
import com.gezicoding.momentservice.data.getmomentlist.MomentVO;
import com.gezicoding.momentservice.exception.DatabaseException;
import com.gezicoding.momentservice.exception.UserException;
import com.gezicoding.momentservice.mapper.MomentMapper;
import com.gezicoding.momentservice.model.Moment;
import com.gezicoding.momentservice.model.MomentComment;
import com.gezicoding.momentservice.model.MomentLike;
import com.gezicoding.momentservice.model.User;
import com.gezicoding.momentservice.service.MomentService;
import com.gezicoding.momentservice.service.FriendService;
import com.gezicoding.momentservice.service.MomentCommentService;
import com.gezicoding.momentservice.service.MomentLikeService;
import com.gezicoding.momentservice.service.MomentNotificationService;
import com.gezicoding.momentservice.service.UserService;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;

@Service
public class MomentServiceImpl extends ServiceImpl<MomentMapper, Moment> implements MomentService {
    
    @Autowired
    private FriendService friendService;

    @Autowired
    private MomentNotificationService momentNotificationService;

    @Autowired
    private UserService userService;


    @Autowired
    private MomentCommentService commentService;

    @Autowired
    private MomentLikeService likeService;

    private Gson gson = new Gson();

    @Override
    public CreateMomentResponse createMoment(CreateMomentRequest request) throws Exception {
        Long userId = Long.parseLong(request.getUserId());
        // 创建朋友圈，并提醒
        return createMomentWithNotification(userId, request.getText(), request.getMediaUrls());
    }       

    /**
     * 创建朋友圈，并提醒
     * @param userId
     * @param text
     * @param mediaUrls
     * @throws Exception
     * @return
     */
    private CreateMomentResponse createMomentWithNotification(Long userId, String text, List<String> mediaUrls) throws Exception {
        // 保存朋友圈
        CreateMomentResponse response = saveMoment(userId, text, mediaUrls);

        // 获取用户信息
        User user = userService.getById(userId);
        String avatar = user != null ? user.getAvatar() : null;

        List<Long> friendIds = friendService.getFriendIdsByUserId(userId);
        momentNotificationService.sendMomentCreationNotification(userId, avatar, response.getMomentId(), friendIds);               

        return response;
    }

    /**
     * 保存朋友圈
     * @param userId
     * @param text
     * @param mediaUrls
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public CreateMomentResponse saveMoment(Long userId, String text, List<String> mediaUrls) {
        // 将URL列表转化位JSON字符串
        String mediaUrl = gson.toJson(mediaUrls);

        Moment moment = createMoment(userId, text, mediaUrl);

        if (!this.save(moment)) {
            throw new DatabaseException(ErrorEnum.DATABASE_ERROR.getCode(), MomentConstants.ERROR_SAVE_FAILED);
        }

        return convertToMomentVO(moment, mediaUrls);
    }

    /**
     * 将Moment实体类转换为CreateMomentResponse响应类
     * @param moment
     * @param urls 媒体URL列表
     * @return CreateMomentResponse响应类
     */
    private CreateMomentResponse convertToMomentVO(Moment moment, List<String> urls) {
        CreateMomentResponse response = new CreateMomentResponse();
        BeanUtil.copyProperties(moment, response);
        response.setMediaUrls(urls);
        return response;
    }

    /**
     * 创建朋友圈实体类
     * @param userId
     * @param text
     * @param mediaUrl
     * @return
     */
    private Moment createMoment(Long userId, String text, String mediaUrls) {
        Moment moment = new Moment();
        Snowflake snowflake = createSnowflake();

        moment.setMomentId(snowflake.nextId());
        moment.setMediaUrl(mediaUrls);
        moment.setText(text);
        moment.setUserId(userId);

        return moment;

    }

    /**
     * 获取朋友圈主人id
     * @param momentId
     * @return
     */
    @Override
    public Long getMomentOwnerId(Long momentId) {
        Moment moment = this.getById(momentId);
        if (moment == null) {
            return null;
        }
        return moment.getUserId();
    }

    /**
     * 创建Snowflake雪花算法
     * @return
     */
    private Snowflake createSnowflake() {
        return IdUtil.getSnowflake(
                Integer.parseInt(ConfigEnum.WORKED_ID.getValue()),
                Integer.parseInt(ConfigEnum.DATACENTER_ID.getValue())
        );
    }

    /**
     * 获取朋友圈列表
     * @param request
     * @return GetMomentListResponse响应类
     */
    @Override
    public GetMomentListResponse getMomentList(GetMomentListRequest request) {
        // 查询自己和自己的好友
        List<Long> friendIds = friendService.getFriendIdsByUserId(request.getUserId());
        friendIds.add(request.getUserId());

        // 查询用户信息
        Map<Long, User> userInfoMap = getUserInfoMap(friendIds);

        // 查询朋友圈
        QueryWrapper<Moment> momentQueryWrapper = new QueryWrapper<>();
        momentQueryWrapper.in("user_id", friendIds).ge("update_time", request.getTime());
        List<Moment> momentList = this.list(momentQueryWrapper);

        List<Long> momentIds = new ArrayList<>();
        for(Moment moment: momentList){
            momentIds.add(moment.getMomentId());
        }


        // 查询点赞
        QueryWrapper<MomentLike> momentLikeQueryWrapper = new QueryWrapper<>();
        momentLikeQueryWrapper.in("moment_id", momentIds).ge("update_time", request.getTime());
        List<MomentLike> momentLikeList = likeService.list(momentLikeQueryWrapper);

        // 查询评论
        QueryWrapper<MomentComment> momentCommentQueryWrapper = new QueryWrapper<>();
        momentCommentQueryWrapper.in("moment_id", momentIds).ge("update_time", request.getTime());
        List<MomentComment> momentCommentList = commentService.list(momentCommentQueryWrapper);

        // 组装结果
        ArrayList<Long> deleteMoment = new ArrayList<>();
        ArrayList<Long> deleteLike = new ArrayList<>();
        ArrayList<Long> deleteComment = new ArrayList<>();

        ArrayList<MomentVO> createMoment = new ArrayList<>();
        ArrayList<MomentLikeVO> createLike = new ArrayList<>();
        ArrayList<MomentCommentVO> createComment = new ArrayList<>();

        for (Moment moment: momentList){
            // 不是自己的好友直接过滤掉
            if (!userInfoMap.containsKey(moment.getUserId())){
                continue;
            }

            if (moment.getDeleteTime() != null){
                deleteMoment.add(moment.getMomentId());

                continue;
            }

            User user = userInfoMap.get(moment.getUserId());
            MomentVO momentVO = new MomentVO();
            momentVO.setMomentId(moment.getMomentId());
            momentVO.setUserId(moment.getUserId());
            momentVO.setUserName(user.getUserName());
            momentVO.setUserAvatar(user.getAvatar());
            momentVO.setText(moment.getText());
            momentVO.setMediaUrl(gson.fromJson(moment.getMediaUrl(), new TypeToken<List<String>>(){}.getType()));
            momentVO.setCreateTime(moment.getCreateTime());
            momentVO.setUpdateTime(moment.getCreateTime());
            momentVO.setDeleteTime(moment.getCreateTime());

            createMoment.add(momentVO);
        }

        for (MomentComment momentComment: momentCommentList){
            // 不是自己的好友直接过滤掉
            if (!userInfoMap.containsKey(momentComment.getUserId())){
                continue;
            }

            if (momentComment.getIsDelete() != 0){
                deleteComment.add(momentComment.getCommentId());

                continue;
            }

            User user = userInfoMap.get(momentComment.getUserId());
            MomentCommentVO momentCommentVO = new MomentCommentVO();
            momentCommentVO.setMomentId(momentComment.getCommentId());
            momentCommentVO.setMomentId(momentComment.getMomentId());
            momentCommentVO.setUserId(momentComment.getUserId());
            momentCommentVO.setUserName(user.getUserName());
            momentCommentVO.setParentCommentId(momentComment.getParentCommentId());
            momentCommentVO.setComment(momentComment.getComment());
            momentCommentVO.setCreateTime(momentComment.getCreateTime());
            momentCommentVO.setUpdateTime(momentComment.getCreateTime());

            createComment.add(momentCommentVO);
        }

        for (MomentLike momentLike: momentLikeList){
            // 不是自己的好友直接过滤掉
            if (!userInfoMap.containsKey(momentLike.getUserId())){
                continue;
            }

            if (momentLike.getIsDelete() != 0){
                deleteLike.add(momentLike.getLikeId());

                continue;
            }

            User user = userInfoMap.get(momentLike.getUserId());
            MomentLikeVO like = new MomentLikeVO();
            like.setLikeId(momentLike.getLikeId());
            like.setMomentId(momentLike.getMomentId());
            like.setUserId(like.getUserId());
            like.setUserName(user.getUserName());
            like.setUserAvatar(user.getAvatar());

            createLike.add(like);
        }

        GetMomentListResponse response= new GetMomentListResponse();
        response.setCreateMoment(createMoment)
                .setCreateLike(createLike)
                .setCreateComment(createComment)
                .setDeleteMoment(deleteMoment)
                .setDeleteLike(deleteLike)
                .setDeleteComment(deleteComment);

        return response;

    }

    /**
     * 获取用户信息Map
     * @param userIds
     * @return
     */
    private Map<Long, User> getUserInfoMap(List<Long> userIds){
        QueryWrapper<User> userQueryWrapper = new QueryWrapper<>();
        userQueryWrapper.in("user_id", userIds);

        List<User> userList = userService.list(userQueryWrapper);
        HashMap<Long, User> userMap = new HashMap<>();

        for(User user: userList){
            userMap.put(user.getUserId(), user);
        }

        return userMap;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DeleteMomentResponse deleteMoment(DeleteMomentRequest request) {
        // 验证朋友圈所有权
        Moment moment = validateMomentOwnership(request.getMomentId(), request.getUserId());

        deleteAssociatedData(request.getMomentId());
        // 标记为删除状态
        moment.setDeleteTime(new Date());
        moment.setUpdateTime(new Date());

        // 更新朋友圈记录
        QueryWrapper<Moment> queryWrapper = createMomentOwnerQuery(request.getMomentId(), request.getUserId());
        boolean update = this.update(moment, queryWrapper);

        if (!update){
            throw new DatabaseException(ErrorEnum.DATABASE_ERROR.getCode(), ErrorEnum.DATABASE_ERROR.getMessage());
        }


        return new DeleteMomentResponse().setMessage(MomentConstants.DELETE_MOMENT_SUCCESS_MSG);

    }


    /**
     * 删除相关数据
     * @param momentId
     */
    private void deleteAssociatedData(Long momentId) {
        deleteAssociatedLikes(momentId);
        deleteAssociatedComments(momentId);
    }

    /**
     * 删除相关点赞
     * @param momentId
     */
    private void deleteAssociatedLikes(Long momentId) {
        QueryWrapper<MomentLike> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(MomentConstants.FIELD_MOMENT_ID, momentId);

        likeService.remove(queryWrapper);
    }


    /**
     * 删除相关评论
     * @param momentId
     */
    private void deleteAssociatedComments(Long momentId) {
        QueryWrapper<MomentComment> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(MomentConstants.FIELD_MOMENT_ID, momentId);

        commentService.remove(queryWrapper);
    }


    /**
     * 验证朋友圈所有权
     * @param momentId
     * @param userId
     * @return
     */
    private Moment validateMomentOwnership(Long momentId, Long userId) {
        QueryWrapper<Moment> queryWrapper = createMomentOwnerQuery(momentId, userId);
        Moment moment = this.getOne(queryWrapper);

        if (moment == null) {
            throw new UserException(ErrorEnum.DELETE_MOMENT_FAILED_MSG);
        }

        return moment;
    }

    /**
     * 创建朋友圈所有权查询条件
     * @param momentId
     * @param userId
     * @return
     */
    private QueryWrapper<Moment> createMomentOwnerQuery(Long momentId, Long userId) {
        QueryWrapper<Moment> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(MomentConstants.FIELD_MOMENT_ID, momentId)
                .eq(MomentConstants.FIELD_USER_ID, userId);

        return queryWrapper;
    }
}
