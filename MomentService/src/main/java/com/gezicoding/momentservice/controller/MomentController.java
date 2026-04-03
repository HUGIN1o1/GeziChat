package com.gezicoding.momentservice.controller;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import com.gezicoding.momentservice.common.Result;
import com.gezicoding.momentservice.data.createComment.CreateCommentRequest;
import com.gezicoding.momentservice.data.createComment.CreateCommentResponse;
import com.gezicoding.momentservice.data.createComment.MomentCommentDTO;
import com.gezicoding.momentservice.data.createmoment.CreateMomentRequest;
import com.gezicoding.momentservice.data.createmoment.CreateMomentResponse;
import com.gezicoding.momentservice.data.deletecomment.DeleteCommentRequest;
import com.gezicoding.momentservice.data.deletecomment.DeleteCommentResponse;
import com.gezicoding.momentservice.data.deletelikemoment.DeleteLikeRequest;
import com.gezicoding.momentservice.data.deletelikemoment.DeleteLikeResponse;
import com.gezicoding.momentservice.data.deletemoment.DeleteMomentRequest;
import com.gezicoding.momentservice.data.deletemoment.DeleteMomentResponse;
import com.gezicoding.momentservice.data.getmomentlist.GetMomentListRequest;
import com.gezicoding.momentservice.data.getmomentlist.GetMomentListResponse;
import com.gezicoding.momentservice.data.likemoment.CreateLikeRequest;
import com.gezicoding.momentservice.data.likemoment.CreateLikeResponse;
import com.gezicoding.momentservice.service.MomentCommentService;
import com.gezicoding.momentservice.service.MomentLikeService;
import com.gezicoding.momentservice.service.MomentService;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/moment")
@Slf4j
@RequiredArgsConstructor
public class MomentController {    @Autowired
    private MomentService momentService;

    @Autowired
    private MomentLikeService momentLikeService;

    @Autowired
    private MomentCommentService momentCommentService;

    @PostMapping("")
    public Result<CreateMomentResponse> createMoment(@Valid @RequestBody CreateMomentRequest request) throws Exception {
        CreateMomentResponse response = momentService.createMoment(request);

        return Result.OK(response);
    }

    @DeleteMapping("/{momentId}")
    public Result<DeleteMomentResponse> deleteMoment(@Valid @ModelAttribute DeleteMomentRequest request) {
        DeleteMomentResponse response = momentService.deleteMoment(request);

       return Result.OK(response);
    }

    @PostMapping("/like/{momentId}")
    public Result<CreateLikeResponse> likeMoment(@PathVariable Long momentId, @Valid @RequestBody CreateLikeRequest request) throws Exception {
        CreateLikeResponse response = momentLikeService.likeMomentResponse(momentId, request);

        return Result.OK(response);
    }

    @DeleteMapping("/like/{momentId}")
    public Result<DeleteLikeResponse> deleteLikeMoment(@Valid @ModelAttribute DeleteLikeRequest request) {
        DeleteLikeResponse response = momentLikeService.deleteLikeMoment(request);

        return Result.OK(response);
    }

    @PostMapping("/comment/{momentId}")
    public Result<CreateCommentResponse> createMoment(
            @NotNull(message = "朋友圈 ID 不能为空") @PathVariable("momentId") Long momentId,
            @Valid @RequestBody MomentCommentDTO momentCommentDTO) throws Exception {
        CreateCommentRequest request = new CreateCommentRequest()
                .setMomentId(momentId)
                .setMomentCommentDTO(momentCommentDTO);


        CreateCommentResponse response = momentCommentService.createComment(request);

        return Result.OK(response);
    }   

    @DeleteMapping("/comment/{momentId}")
    public Result<DeleteCommentResponse> deleteComment(@Valid @ModelAttribute DeleteCommentRequest request) {
        DeleteCommentResponse response = momentCommentService.deleteComment(request);

        return Result.OK(response);
    }

    @GetMapping("/list/{userId}")
    public Result<GetMomentListResponse> getMomentList(@Valid @ModelAttribute GetMomentListRequest request) {
        GetMomentListResponse response = momentService.getMomentList(request);

        return Result.OK(response);
    }
}
