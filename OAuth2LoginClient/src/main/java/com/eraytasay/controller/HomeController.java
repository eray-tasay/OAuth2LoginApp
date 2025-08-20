package com.eraytasay.controller;

import com.eraytasay.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.logging.Logger;

@Controller
public class HomeController {
    private static final Logger LOGGER = Logger.getLogger(HomeController.class.getName());

    private final UserService m_userService;

    public HomeController(UserService userService)
    {
        m_userService = userService;
    }

    @GetMapping("/")
    public String home(Model model, Authentication authentication)
    {
        LOGGER.info("User %s authenticated".formatted(authentication.getName()));
        var user = m_userService.findUserByAuthentication(authentication);

        model.addAttribute("nickname", user.nickname);
        return "home";
    }
}
