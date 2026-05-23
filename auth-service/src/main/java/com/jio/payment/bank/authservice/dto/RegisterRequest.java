package com.jio.payment.bank.authservice.dto;



import com.jio.payment.bank.authservice.Enum.Role;

import lombok.Data;

@Data
public class RegisterRequest {

    private String username;

    private String email;

    private String password;

    private Role role;
}