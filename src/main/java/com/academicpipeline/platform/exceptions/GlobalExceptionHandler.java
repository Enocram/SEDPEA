package com.academicpipeline.platform.exceptions;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public String handleIllegalArgument(IllegalArgumentException exception,
                                        HttpServletRequest request,
                                        Model model) {
        log.warn("Erro de regra de negócio em {}: {}", request.getRequestURI(), exception.getMessage());
        model.addAttribute("status", 400);
        model.addAttribute("message", exception.getMessage());
        return "error";
    }

    @ExceptionHandler(Exception.class)
    public String handleGeneric(Exception exception,
                                HttpServletRequest request,
                                Model model) {
        log.error("Erro inesperado em {}", request.getRequestURI(), exception);
        model.addAttribute("status", 500);
        model.addAttribute("message", "Ocorreu um erro inesperado. Verifique os logs da aplicação.");
        return "error";
    }
}
