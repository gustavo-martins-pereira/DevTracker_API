package com.gustavomp.devtrackerapi.controllers;

import com.gustavomp.devtrackerapi.dtos.requests.user.LoginUserRequestDto;
import com.gustavomp.devtrackerapi.dtos.requests.user.RegisterUserRequestDto;
import com.gustavomp.devtrackerapi.dtos.responses.user.LoginResponseDto;
import com.gustavomp.devtrackerapi.services.user.LoginUserService;
import com.gustavomp.devtrackerapi.services.user.RegisterUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@AllArgsConstructor
public class AuthenticationController {

    private final RegisterUserService registerUserService;
    private final LoginUserService loginUserService;

    @Operation(
            summary = "Register a user"
    )
    @ApiResponse(responseCode = "204", description = "User registered")
    @ApiResponse(responseCode = "400", ref = "BadRequest")
    @ApiResponse(responseCode = "409", ref = "Conflict")
    @PostMapping("/register")
    public ResponseEntity<Void> registerUser(@RequestBody @Valid RegisterUserRequestDto registerUserRequestDto) {
        registerUserService.execute(registerUserRequestDto);

        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Log in",
            description = "Returns a JWT valid for 2 hours, which must be sent in all protected requests."
    )
    @ApiResponse(responseCode = "200", description = "Logged in")
    @ApiResponse(responseCode = "400", ref = "BadRequest")
    @ApiResponse(responseCode = "401", ref = "InvalidCredentials")
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> loginUser(@RequestBody @Valid LoginUserRequestDto loginUserRequestDto) {
        LoginResponseDto loginResponseDto = loginUserService.execute(loginUserRequestDto);

        return ResponseEntity.ok(loginResponseDto);
    }

}
