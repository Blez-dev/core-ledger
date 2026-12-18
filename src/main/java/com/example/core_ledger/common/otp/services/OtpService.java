package com.example.core_ledger.common.otp.services;


import com.example.core_ledger.common.otp.entities.OtpTokens;
import com.example.core_ledger.common.otp.models.OtpRequestDto;
import com.example.core_ledger.common.otp.models.OtpResponseDto;
import com.example.core_ledger.common.otp.repository.OtpRepository;
import com.example.core_ledger.common.models.ApiResponseModel;
import com.example.core_ledger.common.exceptions.BadRequestException;
import com.example.core_ledger.config.ratelimiter.services.RateLimiterService;
import com.example.core_ledger.external.rabbitMq.models.BrokerMessageModel;
import com.example.core_ledger.external.rabbitMq.producer.RabbitMqProducer;
import io.github.bucket4j.Bucket;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class OtpService {
    public OtpService(RateLimiterService rateLimiterService, OtpRepository otpRepository, RabbitMqProducer rabbitMqProducer, BCryptPasswordEncoder bCryptPasswordEncoder) {
        this.rateLimiterService = rateLimiterService;
        this.otpRepository = otpRepository;
        this.rabbitMqProducer = rabbitMqProducer;
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
    }

    private final RateLimiterService rateLimiterService;
    private final OtpRepository otpRepository;
    private final RabbitMqProducer rabbitMqProducer;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;

    @Value("${resend.email.domain}")
    private String emailDomain;

    @Transactional
    public ApiResponseModel<OtpResponseDto> requestOtp(OtpRequestDto requestData) {
    String email= requestData.getEmail();
    OtpTokens otpTokens=new OtpTokens();
    String otpPurpose= requestData.getOtpPurpose();



            //verify otp's purpose
         validateOtpPurpose(otpPurpose);


        //invalidate all pre-existing otp(if they exists at all)
           otpRepository.invalidateOtpCode(email,false);

           //Generate otp
           String otpCode=generateOtp();

           //hash Otp
           String otpHash= bCryptPasswordEncoder.encode(otpCode);

           //send otp message to broker
           Map<String,String> data=new HashMap<>();
           data.put("otpCode",otpCode);
           sendMessageToBroker(emailDomain,email,data);

           //build database record
            otpTokens=buildDatabaseRecord(email,otpHash);

           //Save record
           otpRepository.save(otpTokens);


        //return
    return buildHttpResponse(otpTokens);
    }

    private static void validateOtpPurpose(String otpPurpose) {
        if(!(otpPurpose.equals("REGISTRATION")|| otpPurpose.equals("PASSWORD_RESET")|| otpPurpose.equals("PIN_RESET"))){
            throw new BadRequestException("Invalid Otp Purpose");
        }
    }

    private  ApiResponseModel<OtpResponseDto> buildHttpResponse(OtpTokens otpTokens) {
        ApiResponseModel<OtpResponseDto> apiResponseModel= new ApiResponseModel<>();
        OtpResponseDto otpResponseDto= new OtpResponseDto();
        otpResponseDto.setVerificationCode(otpTokens.getOtpId());
        apiResponseModel.setStatus(true);
        apiResponseModel.setMessage("Otp request successful");
        apiResponseModel.setData(otpResponseDto);
        return apiResponseModel;
    }


    public Bucket createEmailBucket(Long capacity,Long refillRate,Long milliSeconds){
        //Build bucket
        return rateLimiterService.createBucket(capacity,refillRate,milliSeconds);
    }

    public String generateOtp(){
        SecureRandom secureRandom= new SecureRandom();
        int otpCode= secureRandom.nextInt(100000,1000000);
        return String.format("%06d",otpCode);
    }

    public void sendMessageToBroker(String fromEmail,String toEmail,Map<String,String> data){
        BrokerMessageModel brokerMessageModel= new BrokerMessageModel();
        brokerMessageModel.setData(data);
        brokerMessageModel.setFromMail(fromEmail);
        brokerMessageModel.setToMail(toEmail);
    rabbitMqProducer.sendOtpMail(brokerMessageModel);
    }

    public OtpTokens buildDatabaseRecord(String email,String otpHash){
        Instant timeCreated= Instant.now();
        Instant expiresAT= timeCreated.plus(Duration.ofMinutes(15));
        OtpTokens otpTokens=new OtpTokens();
        otpTokens.setOtpId("otp-"+ UUID.randomUUID().toString());
        otpTokens.setOtpPurpose(OtpTokens.OtpPurpose.REGISTRATION);
        otpTokens.setValid(true);
        otpTokens.setEmail(email);
        otpTokens.setOtpHash(otpHash);
        otpTokens.setAttempts(0);
        otpTokens.setCreatedAt(timeCreated);
        otpTokens.setExpiration(expiresAT);
        otpTokens.setVerified(false);
        return otpTokens;
    }

    public void invalidateOtp() {
        otpRepository.invalidateOtp(false,Instant.now());
    }

    public void deleteInvalidOtp() {
        otpRepository.deleteInvalidOtp();
    }

    public Optional<OtpTokens> getData(String verificationToken) {
        return  otpRepository.getOtpData(verificationToken);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void incrementAttempts(String verificationToken) {
        otpRepository.incrementAttempts(verificationToken);
    }
}
