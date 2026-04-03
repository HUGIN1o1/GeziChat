package com.gezicoding.momentservice.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gezicoding.momentservice.constants.ConfigEnum;
import com.gezicoding.momentservice.constants.ErrorEnum;
import com.gezicoding.momentservice.constants.MomentConstants;
import com.gezicoding.momentservice.data.createComment.CreateCommentRequest;
import com.gezicoding.momentservice.data.createComment.CreateCommentResponse;
import com.gezicoding.momentservice.data.createComment.MomentCommentDTO;
import com.gezicoding.momentservice.data.createComment.MomentCommentVO;
import com.gezicoding.momentservice.data.deletecomment.DeleteCommentRequest;
import com.gezicoding.momentservice.data.deletecomment.DeleteCommentResponse;
import com.gezicoding.momentservice.mapper.MomentCommentMapper;
import com.gezicoding.momentservice.model.MomentComment;
import com.gezicoding.momentservice.model.User;
import com.gezicoding.momentservice.service.MomentCommentService;
import com.gezicoding.momentservice.service.MomentNotificationService;
import com.gezicoding.momentservice.service.MomentService;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;
import lombok.extern.slf4j.Slf4j;

import com.gezicoding.momentservice.exception.DatabaseException;
import com.gezicoding.momentservice.exception.UserException;
import com.gezicoding.momentservice.service.UserService;

@Service
@Slf4j
public class MomentCommentServiceImpl extends ServiceImpl<MomentCommentMapper, MomentComment> implements MomentCommentService {

    @Autowired
    private UserService userService;

    @Autowired
    @Lazy
    private MomentService momentService;

    @Autowired
    @Lazy
    private MomentNotificationService notificationService;


    /**
     * 创建评论，并发送通知
     * @param request
     * @return
     * @throws Exception
     */
    @Override
    public CreateCommentResponse createComment(CreateCommentRequest request) throws Exception {
        MomentCommentVO momentCommentVO = createCommentWithNotification(request.getMomentId(), request.getMomentCommentDTO());

        CreateCommentResponse response = new CreateCommentResponse();
        BeanUtils.copyProperties(momentCommentVO, response);

        return response;
    }

    /**
     * 删除评论
     * @param request
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public DeleteCommentResponse deleteComment(DeleteCommentRequest request) {
        // 删除子评论、删除原评论
        deleteCurrentComment(request.getMomentId(), request.getCommentId(), request.getUserId());
        deleteChildComments(request.getMomentId(), request.getCommentId());

        return new DeleteCommentResponse().setMessage(MomentConstants.DELETE_COMMENT_SUCCESS_MSG);
    }

    private void deleteChildComments(Long momentId, Long parentCommentId) {
        QueryWrapper<MomentComment> commentQueryWrapper = new QueryWrapper<>();
        commentQueryWrapper.eq(MomentConstants.FIELD_MOMENT_ID, momentId)
                .eq(MomentConstants.FIELD_PARENT_COMMENT_ID, parentCommentId);

        MomentComment momentComment = new MomentComment();
        momentComment.setIsDelete(MomentConstants.DELETED);
        momentComment.setUpdateTime(new Date());

        this.update(momentComment, commentQueryWrapper);
    }

    private void deleteCurrentComment(Long momentId, Long commentId, Long userId) {
        MomentComment momentComment = this.getById(commentId);

        if (momentComment == null) {
            log.error("删除评论失败；找不到朋友圈：{} 用户：{} 评论：{}",momentId, commentId, userId);

            throw new UserException(ErrorEnum.DELETE_MOMENT_COMMENT_FAIL_msg);
        }

        momentComment.setIsDelete(MomentConstants.DELETED);
        momentComment.setUpdateTime(new Date());

        QueryWrapper<MomentComment> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(MomentConstants.FIELD_MOMENT_ID, momentId);
        queryWrapper.eq(MomentConstants.FIELD_COMMENT_ID, commentId);
        queryWrapper.eq(MomentConstants.FIELD_USER_ID, userId);

        // 更新评论，设置为已经删除
        this.update(momentComment, queryWrapper);
    }

    public MomentCommentVO createCommentWithNotification(Long momentId, MomentCommentDTO momentCommentDTO) throws Exception {
        MomentCommentVO commentVO = createComment(momentId, momentCommentDTO);

        Long momentOwnerId = momentService.getMomentOwnerId(momentId);
        List<Long> receiveIds = new ArrayList<>();

        if (momentOwnerId != null && !momentOwnerId.equals(momentCommentDTO.getUserId())){
            receiveIds.add(momentOwnerId);

            notificationService.sendInteractNotification(momentCommentDTO.getUserId(), momentId, receiveIds);
        }

        return commentVO;
    }

    
    /**
     * 创建评论，然后返回CommentVO用于通知
     * @param momentId
     * @param momentCommentDTO
     * @return
     */
    public MomentCommentVO createComment(Long momentId, MomentCommentDTO momentCommentDTO){
        MomentComment momentComment = createMomentComment(momentId, momentCommentDTO);
        boolean save = this.save(momentComment);

        if(!save){
            log.error("评论保存失败：朋友圈ID: {}, 用户ID: {}", momentId, momentCommentDTO.getUserId());
            throw new DatabaseException("评论保存失败");
        }

        return buildCommentVO(momentComment, momentCommentDTO);
    }

    private MomentCommentVO buildCommentVO(MomentComment momentComment, MomentCommentDTO momentCommentDTO){
        MomentCommentVO momentCommentVO = new MomentCommentVO();
        BeanUtils.copyProperties(momentComment, momentCommentVO);

        User user = userService.getById(momentCommentDTO.getUserId());
        momentCommentVO.setUserName(user.getUserName());

        if (momentCommentVO.getParentCommentId() != null) {
            // 设置父评论信息
            setParentCommentInfo(momentCommentDTO.getParentCommentId(), momentCommentVO);
        }
        return momentCommentVO;
    }

    /**
     * 设置父评论信息
     * @param parentCommentId
     * @param commentVO
     */
    private void setParentCommentInfo(Long parentCommentId, MomentCommentVO commentVO) {
        MomentComment parentComment = this.getById(parentCommentId);
        if (parentComment != null) {
            Long parentUserId = parentComment.getUserId();
            User parentUser = userService.getById(parentUserId);

            commentVO.setParentUserName(parentUser.getUserName());
            commentVO.setParentCommentId(parentComment.getCommentId());
        }
    }

    /**
     * 创建评论，然后返回CommentVO用于通知
     * @param momentId
     * @param momentCommentDTO
     * @return
     */
    private MomentComment createMomentComment(Long momentId, MomentCommentDTO momentCommentDTO){
        MomentComment momentComment = new MomentComment();
        Snowflake snowflake = IdUtil.getSnowflake(
                Integer.parseInt(ConfigEnum.WORKED_ID.getValue()),
                Integer.parseInt(ConfigEnum.DATACENTER_ID.getValue())
        );

        momentComment.setCommentId(snowflake.nextId());
        momentComment.setComment(momentCommentDTO.getComment());
        momentComment.setMomentId(momentId);
        momentComment.setUserId(momentCommentDTO.getUserId());
        momentComment.setIsDelete(MomentConstants.NOT_DELETED);

        // 设置父评论ID（如果有）
        if (momentCommentDTO.getParentCommentId() != null) {
            momentComment.setParentCommentId(momentCommentDTO.getParentCommentId());
        }

        return momentComment;
    }
}
