package com.gezicoding.momentservice.utils;

import java.util.List;

import com.alibaba.fastjson.JSON;
import com.gezicoding.momentservice.constants.ConfigEnum;
import com.gezicoding.momentservice.constants.ErrorEnum;
import com.gezicoding.momentservice.data.createmoment.MomentRTCVO;
import com.gezicoding.momentservice.exception.MessageSendFailureException;
import com.gezicoding.momentservice.exception.ServiceUnavailableException;

import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;



/**
 * 发送HTTP请求工具类
 * @author hugin1_1 邮箱：hugin1_1@sina.com
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class SendHttpRequestUtils {

    /**
     * 默认线程池大小
     */
    private static final int DEFAULT_THREAD_POOL_SIZE = 5;

    /**
     * 服务发现客户端
     */
    private final DiscoveryClient discoveryClient;


    /**
     * 获取RealTimeCommunicationService服务实例
     * @return List<ServiceInstance> RealTimeCommunicationService服务实例列表
     * @throws ServiceUnavailableException 如果RealTimeCommunicationService服务不可用
     */
    private List<ServiceInstance> getServiceInstances() throws ServiceUnavailableException {
        List<ServiceInstance> serviceInstances = discoveryClient.getInstances(ConfigEnum.REAL_TIME_COMMUNICATION_SERVICE.getValue());

        if (serviceInstances == null || serviceInstances.isEmpty()) {
            log.error("RealTimeCommunicationService not available");
            throw new ServiceUnavailableException("RealTimeCommunicationService not available");
        }

        return serviceInstances;
    }

    /**
     * 发送通知
     * @param notificationData
     * @param senderUserId
     * @param notificationType
     * @param momentId
     * @throws Exception
     */
    public void sendNotification(MomentRTCVO notificationData, Long senderUserId, Integer notificationType, Long momentId) throws Exception{
        List<ServiceInstance> serviceInstances = getServiceInstances();
        String requestBody = JSON.toJSONString(notificationData);
        sendRequestToServiceInstnces(serviceInstances, requestBody);
    }

    /**
     * 发送请求到多个实例
     * @param serviceInstances
     * @param requestBodyJson
     */
    private void sendRequestToServiceInstnces(List<ServiceInstance> serviceInstances, String requestBodyJson) {
        ExecutorService executorService = Executors.newFixedThreadPool(DEFAULT_THREAD_POOL_SIZE);

        OkHttpClient client = new OkHttpClient();
        MediaType mediaType = okhttp3.MediaType.get(ConfigEnum.MEDIA_TYPE.getValue());
        RequestBody requestBody = RequestBody.create(mediaType, requestBodyJson);

        for (ServiceInstance instance : serviceInstances) {
            executorService.submit(() -> {
                sendRequestToInstance(instance, client, requestBody, requestBodyJson);
            });
        }

        // 关闭线程池
        executorService.shutdown();
    }

    /**
     * 单个实例发送请求
     * @param instance
     * @param clinet
     * @param requestBody
     * @param originalJson
     */
    private void sendRequestToInstance(ServiceInstance instance, OkHttpClient clinet, RequestBody requestBody, String originalJson) {
        try {
            String url = instance.getUri().toString() + ConfigEnum.NOTICE_URL.getValue();
            Request request = new Request.Builder()
                .url(url)
                .post(requestBody)
                .build();

            clinet.newCall(request).execute();
            log.debug("成功向URL{}发送通知", url);
        } catch (Exception e) {
            log.error("向实例 {} 发送通知失败: {}", instance.getUri(), e.getMessage());

            throw new MessageSendFailureException(
                ErrorEnum.MESSAGE_SEND_FAILURE,
                originalJson,
                e
            );
        }
    }
}
