package com.wizeline.core.controller;

import com.wizeline.core.dto.UserProfileDto;
import com.wizeline.core.service.UserProfileService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/profiles")
public class ProfileController {

    private final UserProfileService userProfileService;

    public ProfileController(UserProfileService userProfileService) {
        this.userProfileService = userProfileService;
    }

    @PostMapping
    public ResponseEntity<UserProfileDto> createUser(@RequestBody UserProfileDto userProfileDto) {
        UserProfileDto createdUser = userProfileService.createUserProfile(userProfileDto);
        return new ResponseEntity<>(createdUser, HttpStatus.CREATED);
    }
}
