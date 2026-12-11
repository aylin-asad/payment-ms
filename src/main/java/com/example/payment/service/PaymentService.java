package com.example.payment.service;

import com.example.payment.client.AccountClient;
import com.example.payment.dto.*;
import com.example.payment.entity.*;
import com.example.payment.exception.ApiException;
import com.example.payment.repository.PaymentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service
public class PaymentService {
    private final AccountClient accounts;
    private final PaymentRepository payments;
    public PaymentService(AccountClient accounts,PaymentRepository payments){this.accounts=accounts;this.payments=payments;}
    @Transactional public PaymentDto create(CreatePaymentRequest request){
        AccountDto account=accounts.getByAccountNumber(request.accountNumber());
        if(account==null || account.id()==null) throw new ApiException(HttpStatus.BAD_GATEWAY,"Invalid account service response");
        if(account.status()!=AccountStatus.ACTIVE) throw new ApiException(HttpStatus.BAD_REQUEST,"Hesab aktiv deyil");
        if(account.currency()!=request.currency()) throw new ApiException(HttpStatus.BAD_REQUEST,"Hesabın valyutası uyğun deyil");
        Payment payment=new Payment(account.id(),account.accountNumber(),request.amount(),request.currency(),request.description());
        return PaymentDto.from(payments.save(payment));
    }
    @Transactional(readOnly=true) public PaymentDto get(Long id){
        return payments.findById(id).map(PaymentDto::from).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Ödəniş tapılmadı: "+id));
    }
    @Transactional(readOnly=true) public List<PaymentDto> list(String number){
        return payments.findByAccountNumberOrderByIdAsc(number).stream().map(PaymentDto::from).toList();
    }
}