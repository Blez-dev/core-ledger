package com.example.core_ledger.common.otp.controllers;


import com.example.core_ledger.common.otp.models.OtpRequestDto;
import com.example.core_ledger.common.otp.models.OtpResponseDto;
import com.example.core_ledger.common.otp.services.OtpService;
import com.example.core_ledger.common.models.ApiResponseModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@Controller
public class OtpController {


private final OtpService otpService;

    public OtpController(OtpService otpService) {
        this.otpService = otpService;
    }

    @PostMapping("/otp/send")
    public ResponseEntity<ApiResponseModel<OtpResponseDto>> requestOtp(@RequestBody OtpRequestDto requestData){
        ApiResponseModel<OtpResponseDto> apiResponseModel= otpService.requestOtp(requestData);
        return  ResponseEntity.status(HttpStatus.ACCEPTED).body(apiResponseModel);
    }
}
