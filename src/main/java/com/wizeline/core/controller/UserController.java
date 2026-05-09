package com.wizeline.core.controller;

import com.wizeline.core.CreateUserRequest;
import com.wizeline.core.dto.UserResponse;
import com.wizeline.core.mapper.UserMapper;
import com.wizeline.core.security.CustomUserDetails;
import com.wizeline.core.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.nio.file.attribute.UserPrincipalNotFoundException;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/v1/users")
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;

    /**
     * Endpoint para obtener la información del usuario actualmente autenticado.
     * @param currentUser El objeto UserDetails inyectado por Spring Security.
     * @return La información del usuario en formato UserResponse.
     */
    @GetMapping("/me")
    public UserResponse getMe(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return userMapper.toResponse(currentUser.getUser());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(
            @RequestBody @Valid CreateUserRequest request) {
        return userService.createUser(request);
    }

    /**
     * Endpoint para obtener un usuario por su ID.
     * La expresión regular {id:\\d+} asegura que solo se capturen valores numéricos.
     */
    @GetMapping("/{id:\\d+}")
    public UserResponse getById(@PathVariable Long id) throws UserPrincipalNotFoundException {
        return userService.findById(id);
    }

    @GetMapping
    public Page<UserResponse> getAll(
            @PageableDefault(size = 20, sort = "createdAt",
                    direction = Sort.Direction.DESC) Pageable pageable) {
        return userService.findAll(pageable);
    }
}
