package com.gezicoding.momentservice.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gezicoding.momentservice.data.createmoment.CreateMomentRequest;
import com.gezicoding.momentservice.data.createmoment.CreateMomentResponse;
import com.gezicoding.momentservice.data.deletemoment.DeleteMomentRequest;
import com.gezicoding.momentservice.data.deletemoment.DeleteMomentResponse;
import com.gezicoding.momentservice.data.getmomentlist.GetMomentListRequest;
import com.gezicoding.momentservice.data.getmomentlist.GetMomentListResponse;
import com.gezicoding.momentservice.model.Moment;

/**
 * 朋友圈服务
 */
public interface MomentService extends IService<Moment> {

    /**
     * 创建朋友圈
     * @param request
     * @return
     * @throws Exception
     */
    public CreateMomentResponse createMoment(CreateMomentRequest request) throws Exception;

    /**
     * 获取朋友圈所有者ID
     * @param momentId
     * @return
     */
    public Long getMomentOwnerId(Long momentId);


    /**
     * 获取朋友圈列表
     * @param request
     * @return
     */
    GetMomentListResponse getMomentList(GetMomentListRequest request);

    /**
     * 删除朋友圈
     * @param request
     * @return
     */
    DeleteMomentResponse deleteMoment(DeleteMomentRequest request);

}
