package com.jio.payment.bank.authservice.dto;

import lombok.Data;

@Data
public class LoginRequest {

    private String username;

    private String password;
}
