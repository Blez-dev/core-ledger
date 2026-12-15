package com.example.core_ledger.common.schedulers;


import com.example.core_ledger.common.otp.services.OtpService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class AppSchedulers {
    private final OtpService otpService;

    public AppSchedulers(OtpService otpService) {
        this.otpService = otpService;
    }

    @Scheduled(initialDelay = 1_800_000, fixedDelay =1_800_000 )
    public void invalidateOtp(){
        otpService.invalidateOtp();
    }


    @Scheduled(initialDelay = 20_000_000, fixedDelay =20_000_000 )
    public void deleteInvalidOtp(){
        otpService.deleteInvalidOtp();
    }

}
