package com.wizeline.core.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

public class CreateCustomerRequest {

    @NotNull
    private String name;
    @Email
    private String email;
    private String city;

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getCity() {
        return city;
    }
}
