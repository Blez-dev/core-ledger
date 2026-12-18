package com.example.core_ledger.auth.services;


import com.example.core_ledger.auth.entities.Users;
import com.example.core_ledger.auth.models.RegistrationRequestDto;
import com.example.core_ledger.auth.models.RegistrationResponseDto;
import com.example.core_ledger.auth.repositories.UserRepository;
import com.example.core_ledger.common.exceptions.BadRequestException;
import com.example.core_ledger.common.exceptions.models.CustomResourceNotFoundException;
import com.example.core_ledger.common.models.ApiResponseModel;
import com.example.core_ledger.common.otp.entities.OtpTokens;
import com.example.core_ledger.common.otp.services.OtpService;
import com.example.core_ledger.customers.entities.Customers;
import com.example.core_ledger.customers.services.CustomerService;
import com.example.core_ledger.external.rabbitMq.models.BrokerMessageModel;
import com.example.core_ledger.external.rabbitMq.producer.RabbitMqProducer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class AuthService {


    private final UserService userService;
    private  final OtpService otpService;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;
    private final CustomerService customerService;
    private final RabbitMqProducer rabbitMqProducer;


    public AuthService(UserService userService, OtpService otpService, BCryptPasswordEncoder bCryptPasswordEncoder, CustomerService customerService, RabbitMqProducer rabbitMqProducer) {
        this.userService = userService;
        this.otpService = otpService;
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
        this.customerService = customerService;
        this.rabbitMqProducer = rabbitMqProducer;
    }

    @Value("${resend.email.domain}")
    private String fromMail;



    @Transactional
    public ApiResponseModel<RegistrationResponseDto> register( RegistrationRequestDto requestDto) {
        String email= requestDto.getEmail();
        String otpCode=requestDto.getOtpCode().toString();
        String verificationToken= requestDto.getVerificationToken();
        String password= requestDto.getPassword();
        String userId= "user-"+ UUID.randomUUID().toString();
        String firstname= requestDto.getFirstName();
        String lastName= requestDto.getLastName();
        Instant createdAt= Instant.now();
        String customerId= "cst-"+UUID.randomUUID().toString();
        LocalDate dob=requestDto.getDateOfBirth();
        String address= requestDto.getAddress();

        //Verify email is unique
        verifyEmail(email);

        //verify otpCode using verificationToken(also otp_id)
        verifyOtpCode(verificationToken, email, otpCode);

        //Hash Password
        String hashedPassword= bCryptPasswordEncoder.encode(password);

        //Build user  record
        Users users= new Users();
        buildUserObject(users, userId, email, hashedPassword,createdAt);

        //build customer record
        Customers customers= new Customers();
        buildCustomerObject(customers, email, firstname, lastName, users, customerId, dob, address, createdAt);
        //save record
        userService.saveUser(users);
        customerService.saveCustomer(customers);

        //send registration notification to broker
        emailToBroker(email, createdAt, firstname);

        //build response
        ApiResponseModel<RegistrationResponseDto> responseDto= new ApiResponseModel<>();
        buildHttpResponse(responseDto, email, customerId, userId);

        //return  response
        return  responseDto;
    }

    private static void buildHttpResponse(ApiResponseModel<RegistrationResponseDto> responseDto, String email, String customerId, String userId) {
        responseDto.setStatus(true);
        responseDto.setMessage("Registration Successful");
        RegistrationResponseDto resData= new RegistrationResponseDto();
        resData.setVerified(true);
        resData.setEmail(email);
        resData.setCustomerId(customerId);
        resData.setUserId(userId);
        responseDto.setData(resData);
    }

    private void emailToBroker(String email, Instant createdAt, String firstname) {
        BrokerMessageModel brokerMessageModel=new BrokerMessageModel();
        brokerMessageModel.setFromMail(fromMail);
        brokerMessageModel.setToMail(email);
        Map<String,String> data= new HashMap<>();
        data.put("createdAt", createdAt.toString());
        data.put("firstName", firstname);
        brokerMessageModel.setData(data);
        rabbitMqProducer.sendRegistrationMail(brokerMessageModel);
    }

    private static void buildCustomerObject(Customers customers, String email, String firstname, String lastName, Users users, String customerId, LocalDate dob, String address, Instant createdAt) {
        customers.setEmail(email);
        customers.setFirstName(firstname);
        customers.setLastName(lastName);
        customers.setUsers(users);
        customers.setCustomerId(customerId);
        customers.setDateOfBirth(dob);
        customers.setAddress(address);
        customers.setCreatedAt(createdAt);
    }

    private static void buildUserObject(Users users, String userId, String email, String hashedPassword,Instant createdAt) {
        users.setUserId(userId);
        users.setRole(Users.Role.USER);
        users.setEmail(email);
        users.setEnabled(true);
        users.setCreatedAt(createdAt);
        users.setPasswordHash(hashedPassword);
    }

    private void verifyOtpCode(String verificationToken, String email, String otpCode) {
        Optional<OtpTokens> otpTokens= otpService.getData(verificationToken);
        //verify verificationToken
        if(otpTokens.isEmpty()){
            throw new CustomResourceNotFoundException("Invalid verification Token/otp");
        }
        OtpTokens otpToken= otpTokens.get();
        //verify attempts
        if(otpToken.getAttempts()==3){
            throw new BadRequestException("invalid otp");
        }
        //increment attempts
        otpService.incrementAttempts(verificationToken);

        //check that it's valid
        if(!otpToken.isValid()){
            throw new BadRequestException("Invalid otp Code");
        }
        //check purpose
        String purpose =otpToken.getOtpPurpose().toString();
        if(!purpose.equals("REGISTRATION")){
            throw new BadRequestException("Invalid otp Code");
        }
        //Check email
        if(!email.equals(otpToken.getEmail())){
            throw new BadRequestException("Invalid otp Code");
        }
        //compare otp Hash
        String otp= bCryptPasswordEncoder.encode(otpCode);
        boolean isValid= bCryptPasswordEncoder.matches(otpCode,otpToken.getOtpHash());
        if(!isValid){
            throw new BadRequestException("Invalid otp Code");
        }
    }

    private void verifyEmail(String email) {
        Optional<Users> users= userService.findByEmail(email);
        if(!users.isEmpty()){
            throw new BadRequestException("Email Exists");
        }
    }



}
