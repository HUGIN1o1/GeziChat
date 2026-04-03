package com.gezicoding.authenservice.config;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.alibaba.fastjson.JSON;
import com.gezicoding.authenservice.common.Result;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Component
public class SourceHandler implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        String header = request.getHeader("X-Request-Source");
        if (!"InfiniteChat-GateWay".equals(header)) {
            refuseResult(response);
            return false;
        }
        return true;
    }

    public void refuseResult(HttpServletResponse response) throws Exception {
        response.setContentType("text/html;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setStatus(HttpStatus.BAD_REQUEST.value());
        Result<Object> result = new Result<>().setCode(40301).setMsg("非法请求来源");
        response.getWriter().print(JSON.toJSONString(result));
        response.getWriter().flush();
    }

}
