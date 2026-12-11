package com.example.payment.config;

import com.example.payment.client.AccountErrorDecoder;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.Logger;
import feign.RequestInterceptor;
import feign.Retryer;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import java.util.UUID;

// Intentionally NOT annotated with @Configuration: scoped to AccountClient.
public class AccountClientConfig {
    @Bean public RequestInterceptor authRelayInterceptor(){
        return template -> {
            String requestId=null;
            if(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs){
                var request=attrs.getRequest();
                String authorization=request.getHeader("Authorization");
                if(authorization!=null && !authorization.isBlank()) template.header("Authorization",authorization);
                requestId=request.getHeader("X-Request-Id");
                if(requestId==null || requestId.isBlank()) requestId=(String)request.getAttribute(RequestIdFilter.ATTRIBUTE);
            }
            if(requestId==null || requestId.isBlank()) requestId=UUID.randomUUID().toString();
            template.header("X-Request-Id",requestId);
        };
    }
    @Bean public ErrorDecoder accountErrorDecoder(ObjectMapper mapper){return new AccountErrorDecoder(mapper);}
    @Bean public Logger.Level accountFeignLogLevel(){return Logger.Level.BASIC;}
    @Bean public Retryer accountRetryer(){return Retryer.NEVER_RETRY;}
}