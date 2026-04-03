package com.gezicoding.authenservice.config;

import java.util.ArrayList;
import java.util.Arrays;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class Interceptors implements WebMvcConfigurer {
    @Autowired
    private SourceHandler sourceHandler;

    @Autowired
    private JwtHandler jwtHandler;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(sourceHandler)
                .addPathPatterns("/**");
        registry.addInterceptor(jwtHandler)
                .addPathPatterns(
                    new ArrayList<String> (Arrays.asList("/api/v1/user/avatar")
                ));
    }

}
