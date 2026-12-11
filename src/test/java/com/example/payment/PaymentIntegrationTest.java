package com.example.payment;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import com.example.payment.repository.PaymentRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties={
    "spring.datasource.url=jdbc:h2:mem:paymenttest;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.sql.init.mode=never"})
@AutoConfigureMockMvc
class PaymentIntegrationTest {
    static final WireMockServer mock=new WireMockServer(WireMockConfiguration.options().dynamicPort());
    static final String PATH="/api/accounts/by-number/AZ0000000000000001";
    static {mock.start();}
    @DynamicPropertySource static void config(DynamicPropertyRegistry registry){registry.add("account-service.url",mock::baseUrl);}
    @Autowired MockMvc mvc;
    @Autowired PaymentRepository repository;
    @BeforeEach void reset(){mock.resetAll();repository.deleteAll();}
    @AfterAll static void finish(){mock.stop();}
    private void stubAccount(String status,String currency){
        mock.stubFor(get(urlEqualTo(PATH)).willReturn(okJson(
            "{\"id\":1,\"accountNumber\":\"AZ0000000000000001\",\"status\":\""+status+"\",\"currency\":\""+currency+"\",\"balance\":100,\"userId\":1}")));
    }
    private ResultActions pay(String token) throws Exception {
        var request=org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/payments")
            .header("X-Request-Id","test-trace-123").contentType("application/json")
            .content(""" 
                {"accountNumber":"AZ0000000000000001","amount":12.50,"currency":"AZN","description":"test"}
                """);
        if(token!=null) request.header("Authorization",token);
        return mvc.perform(request);
    }
    @Test void createsAndRelaysHeaders() throws Exception {
        stubAccount("ACTIVE","AZN");
        pay("Bearer test-token").andExpect(status().isCreated()).andExpect(jsonPath("$.accountId").value(1))
            .andExpect(jsonPath("$.status").value("COMPLETED")).andExpect(header().string("X-Request-Id","test-trace-123"));
        mock.verify(getRequestedFor(urlEqualTo(PATH)).withHeader("Authorization",equalTo("Bearer test-token"))
            .withHeader("X-Request-Id",equalTo("test-trace-123")));
        assertEquals(1L,repository.count());
    }
    @Test void noTokenIsForwardedAsNoToken() throws Exception {
        mock.stubFor(get(urlEqualTo(PATH)).willReturn(aResponse().withStatus(401)
            .withHeader("Content-Type","application/json").withBody("{\"message\":\"missing token\"}")));
        pay(null).andExpect(status().isUnauthorized()).andExpect(jsonPath("$.message").value("missing token"));
        mock.verify(getRequestedFor(urlEqualTo(PATH)).withHeader("Authorization",absent()));
        assertEquals(0,repository.count());
    }
    @Test void remoteErrors() throws Exception {
        for(int remote:new int[]{404,403,500}){
            mock.stubFor(get(urlEqualTo(PATH)).willReturn(aResponse().withStatus(remote)
                .withHeader("Content-Type","application/json").withBody("{\"message\":\"remote error\"}")));
            pay("Bearer t").andExpect(status().is(remote==500?503:remote)).andExpect(jsonPath("$.message").value("remote error"));
        }
        assertEquals(0,repository.count());
    }
    @Test void rejectedAccounts() throws Exception {
        stubAccount("BLOCKED","AZN");
        pay("Bearer t").andExpect(status().isBadRequest());
        stubAccount("ACTIVE","USD");
        pay("Bearer t").andExpect(status().isBadRequest());
        assertEquals(0,repository.count());
    }
    @Test void readTimeoutBecomes503() throws Exception {
        mock.stubFor(get(urlEqualTo(PATH)).willReturn(okJson("{}").withFixedDelay(4000)));
        pay("Bearer t").andExpect(status().isServiceUnavailable());
        assertEquals(0,repository.count());
    }
}