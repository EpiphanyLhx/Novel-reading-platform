package com.qidian.reading.config;

import com.qidian.common.constant.AuthConstant;
import com.qidian.common.utils.UserContext;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FeignInterceptor {
    @Bean
    public RequestInterceptor requestInterceptor() {
        return (RequestTemplate template) -> {
            Long userId = UserContext.getUserId();
            if (userId != null) {
                template.header(AuthConstant.USER_ID_KEY, String.valueOf(userId));
            }
        };
    }
}
