package com.TPE.GestionCommandeLivraison.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginWebController {

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/error-403")
    public String accessDenied() {
        return "error-403";
    }
}
