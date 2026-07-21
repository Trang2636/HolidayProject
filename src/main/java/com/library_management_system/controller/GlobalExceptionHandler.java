package com.library_management_system.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({IllegalArgumentException.class, DataIntegrityViolationException.class})
    public String handleBusinessError(Exception exception,
                                      HttpServletRequest request,
                                      RedirectAttributes redirectAttributes) {
        String message = exception instanceof DataIntegrityViolationException
                ? "Khong the thuc hien thao tac vi du lieu dang duoc su dung"
                : exception.getMessage();
        redirectAttributes.addFlashAttribute("errorMessage", message);
        String referer = request.getHeader("Referer");
        return "redirect:" + (referer == null || referer.isBlank() ? "/dashboard" : referer);
    }
}
