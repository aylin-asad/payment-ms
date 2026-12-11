package com.example.payment.client;

import com.example.payment.exception.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.Response;
import feign.codec.ErrorDecoder;
import java.io.InputStream;
import org.springframework.http.HttpStatus;
public class AccountErrorDecoder implements ErrorDecoder {
    private final ObjectMapper mapper;
    public AccountErrorDecoder(ObjectMapper mapper){this.mapper=mapper;}
    @Override public Exception decode(String methodKey,Response response){
        String message=readMessage(response);
        String number=response.request().url().substring(response.request().url().lastIndexOf('/')+1);
        return switch(response.status()){
            case 404 -> new AccountNotFoundException(message!=null?message:"Hesab tapılmadı: "+number);
            case 401 -> new UnauthorizedException(message!=null?message:"Unauthorized");
            case 403 -> new ForbiddenException(message!=null?message:"Forbidden");
            default -> {
                if(response.status()>=500) yield new AccountServiceUnavailableException(message!=null?message:"Account service is unavailable");
                HttpStatus status=HttpStatus.resolve(response.status());
                yield new ApiException(status!=null && status.is4xxClientError()?status:HttpStatus.BAD_GATEWAY,
                    message!=null?message:"Account service request failed");
            }
        };
    }
    private String readMessage(Response response){
        if(response.body()==null) return null;
        try(InputStream stream=response.body().asInputStream()){
            String message=mapper.readTree(stream).path("message").asText(null);
            return message==null || message.isBlank()?null:message;
        }catch(Exception ex){return null;}
    }
}