package com.example.payment.client;

import com.example.payment.exception.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.*;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class AccountErrorDecoderTest {
    private final AccountErrorDecoder decoder=new AccountErrorDecoder(new ObjectMapper());
    private Exception error(int code,String body){
        Request r=Request.create(Request.HttpMethod.GET,"http://account/api/accounts/by-number/AZ123",Map.of(),null,StandardCharsets.UTF_8,null);
        Response response=Response.builder().status(code).reason("error").request(r).headers(Map.of()).body(body,StandardCharsets.UTF_8).build();
        return decoder.decode("AccountClient#getByAccountNumber",response);
    }
    @Test void mapsStatusesAndMessage(){
        assertInstanceOf(AccountNotFoundException.class,error(404,"{}"));
        assertEquals("Hesab tapılmadı: AZ123",error(404,"{}").getMessage());
        assertInstanceOf(UnauthorizedException.class,error(401,"{}"));
        assertInstanceOf(ForbiddenException.class,error(403,"{}"));
        assertInstanceOf(AccountServiceUnavailableException.class,error(500,"{}"));
        assertInstanceOf(AccountServiceUnavailableException.class,error(503,"{}"));
        assertEquals("custom",error(404,"{\"message\":\"custom\"}").getMessage());
        assertInstanceOf(AccountNotFoundException.class,error(404,"not-json"));
    }
}