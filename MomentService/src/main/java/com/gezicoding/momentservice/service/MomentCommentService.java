package com.gezicoding.momentservice.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gezicoding.momentservice.data.createComment.CreateCommentRequest;
import com.gezicoding.momentservice.data.createComment.CreateCommentResponse;
import com.gezicoding.momentservice.data.deletecomment.DeleteCommentRequest;
import com.gezicoding.momentservice.data.deletecomment.DeleteCommentResponse;
import com.gezicoding.momentservice.model.MomentComment;

public interface MomentCommentService extends IService<MomentComment> {

    /**
     * 创建评论
     * @param request
     * @return
     * @throws Exception
     */
    CreateCommentResponse createComment(CreateCommentRequest request) throws Exception;


    /**
     * 删除评论
     * @param 评论ID
     * @return
     */
    DeleteCommentResponse deleteComment(DeleteCommentRequest request);

}
