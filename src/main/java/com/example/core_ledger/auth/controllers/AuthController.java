package com.example.core_ledger.auth.controllers;


import com.example.core_ledger.auth.models.RegistrationRequestDto;
import com.example.core_ledger.auth.models.RegistrationResponseDto;
import com.example.core_ledger.auth.services.AuthService;
import com.example.core_ledger.common.models.ApiResponseModel;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/api/v1")
public class AuthController {

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    private final AuthService authService;

    @PostMapping("/auth/register")
    public ResponseEntity<ApiResponseModel<RegistrationResponseDto>> register(  @RequestBody RegistrationRequestDto requestDto){
                ApiResponseModel<RegistrationResponseDto> responseDto= authService.register(requestDto);
                return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
    }
}
