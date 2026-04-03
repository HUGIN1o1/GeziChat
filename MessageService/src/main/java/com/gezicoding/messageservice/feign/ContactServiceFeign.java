package com.gezicoding.messageservice.feign;

import com.gezicoding.messageservice.common.Result;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * FeignClient for ContactService
 * @author 戈梓闻
 * @date 2026/3/14
 */
@FeignClient("ContactService")
public interface ContactServiceFeign {
    
    @GetMapping("/api/v1/contact/user")
    Result<?> getUser();
}
