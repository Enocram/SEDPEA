package com.academicpipeline.platform.controllers;

import com.academicpipeline.platform.dto.RegistrationDto;
import com.academicpipeline.platform.services.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Slf4j
@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("registration", new RegistrationDto());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute("registration") RegistrationDto registrationDto,
                           RedirectAttributes redirectAttributes) {
        userService.register(registrationDto);
        log.info("Cadastro finalizado para e-mail: {}", registrationDto.getEmail());
        redirectAttributes.addFlashAttribute("successMessage", "Conta criada com sucesso. Faça login para continuar.");
        return "redirect:/login";
    }
}
