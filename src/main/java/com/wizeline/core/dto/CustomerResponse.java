package com.wizeline.core.dto;

public class CustomerResponse {
    private Long id;
    private String name;
    private String email;
    private String city;

    public CustomerResponse(Long id, String name, String email, String city) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.city = city;
    }

    public Long getId() {
        return id;
    }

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
