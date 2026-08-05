package com.nosql.rpgadmin.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.validation.BindException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Xử lý lỗi toàn cục.
 * Trả về trang lỗi thân thiện thay vì HTTP 500 trắng.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(NoHandlerFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(NoHandlerFoundException ex, Model model, HttpServletRequest request) {
        log.warn("404 Not Found: {}", request.getRequestURI());
        model.addAttribute("errorCode", 404);
        model.addAttribute("errorMessage", "Trang không tồn tại");
        model.addAttribute("errorDetail", "Địa chỉ " + request.getRequestURI() + " không tìm thấy.");
        model.addAttribute("requestUri", request.getRequestURI());
        return "error/404";
    }

    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNoResource(NoResourceFoundException ex, Model model, HttpServletRequest request) {
        if (!"/favicon.ico".equals(request.getRequestURI())) {
            log.warn("Resource not found: {}", request.getRequestURI());
        }
        model.addAttribute("errorCode", 404);
        model.addAttribute("errorMessage", "Trang không tồn tại");
        model.addAttribute("errorDetail", "Địa chỉ không tìm thấy.");
        model.addAttribute("requestUri", request.getRequestURI());
        return "error/404";
    }

    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleBindException(BindException ex, Model model, HttpServletRequest request) {
        log.warn("Validation error: {}", ex.getMessage());
        model.addAttribute("errorCode", 400);
        model.addAttribute("errorMessage", "Dữ liệu không hợp lệ");
        model.addAttribute("errorDetail", "Vui lòng kiểm tra lại thông tin nhập.");
        model.addAttribute("requestUri", request.getRequestURI());
        return "error/400";
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleGeneral(Exception ex, Model model, HttpServletRequest request) {
        log.error("Unhandled error at {}: {}", request.getRequestURI(), ex.getMessage(), ex);
        model.addAttribute("errorCode", 500);
        model.addAttribute("errorMessage", "Lỗi hệ thống");
        model.addAttribute("errorDetail", "Đã xảy ra lỗi. Vui lòng thử lại sau.");
        model.addAttribute("requestUri", request.getRequestURI());
        return "error/500";
    }
}
