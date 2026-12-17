package com.gestion.authservice.service;

import com.gestion.authservice.dto.AuthResponse;
import com.gestion.authservice.dto.SigninRequest;
import com.gestion.authservice.dto.SignupRequest;

public interface IServiceAuth {

    AuthResponse signup(SignupRequest demande);

    AuthResponse signin(SigninRequest demande);
}