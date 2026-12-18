package com.example.core_ledger.common.otp.repository;

import com.example.core_ledger.common.otp.entities.OtpTokens;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;


@Repository
public interface OtpRepository extends JpaRepository<OtpTokens,String> {

    @Modifying
    @Transactional
    @Query(value = "update otp_tokens set is_valid=?2 where email=?1",nativeQuery = true)
    void invalidateOtpCode(String email,boolean truthValue);



    @Modifying
    @Transactional
    @Query(value = "update otp_tokens set is_valid=?1 where expiration<=?2 and is_valid=true",nativeQuery = true)
    void invalidateOtp(boolean value, Instant time);


    @Modifying
    @Transactional
    @Query(value = "delete from otp_tokens where is_valid=false",nativeQuery = true)
    void deleteInvalidOtp();

    @Query(value ="select * from otp_tokens where otp_id=?1", nativeQuery = true)
    Optional<OtpTokens> getOtpData(String otpId);

    @Modifying
    @Transactional
    @Query(value = "update otp_tokens set attempts=attempts+1 where otp_id=?1 ", nativeQuery = true)
    void incrementAttempts(String verificationToken);
}
