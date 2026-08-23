package com.studio.ASP.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AdminLoginResponse {

    private Integer statusCode;

    private String message;

    private String token;
}