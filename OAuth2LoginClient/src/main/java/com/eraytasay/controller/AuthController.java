package com.eraytasay.controller;

import com.eraytasay.dto.UserSaveDto;
import com.eraytasay.service.UserService;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.logging.Level;
import java.util.logging.Logger;

@Controller
public class AuthController {
    private static final Logger LOGGER = Logger.getLogger(AuthController.class.getName());

    private final UserService m_userService;

    public AuthController(UserService userService)
    {
        m_userService = userService;
    }

    @GetMapping("/login")
    public String login()
    {
        return "login";
    }

    @PostMapping(value = "/register", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public String registerPost(UserSaveDto userSaveDto)
    {
        LOGGER.info("User %s save request arrived".formatted(userSaveDto.getUsername()));

        try {
            m_userService.saveUser(userSaveDto);

            LOGGER.info("User %s is saved successfully".formatted(userSaveDto.getUsername()));

            return "redirect:/login";
        }
        catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "User %s could not be saved".formatted(userSaveDto.getUsername()), ex);

            return "redirect:/register?error";
        }
    }

    @GetMapping("/register")
    public String registerGet()
    {
        return "register";
    }
}
