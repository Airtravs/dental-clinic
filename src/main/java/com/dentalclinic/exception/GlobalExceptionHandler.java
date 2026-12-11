package com.dentalclinic.exception;

import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.ui.Model;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.dao.DataIntegrityViolationException;

/** Понятные ошибки без раскрытия SQL, медицинских данных и трассировок. */
@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String forbidden() {
        return "error/403";
    }

    @ExceptionHandler({
        ResponseStatusException.class,
        org.springframework.web.servlet.resource.NoResourceFoundException.class
    })
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String missing() {
        return "error/404";
    }

    @ExceptionHandler({
        IllegalArgumentException.class,
        MethodArgumentTypeMismatchException.class,
        MissingServletRequestParameterException.class,
        DataIntegrityViolationException.class
    })
    public String invalid(Exception e, HttpServletRequest request, RedirectAttributes f, Model m) {
        String message =
                e instanceof IllegalArgumentException
                                && !(e instanceof MethodArgumentTypeMismatchException)
                        ? e.getMessage()
                        : e instanceof DataIntegrityViolationException
                                ? "Данные связаны с другими объектами или уже заняты. Обновите страницу."
                                : "Проверьте обязательные поля, дату и время";
        if ("POST".equals(request.getMethod())) {
            String back = "/";
            try {
                URI ref = URI.create(request.getHeader("Referer"));
                if (request.getServerName().equals(ref.getHost())
                        && ref.getPort() == request.getServerPort()
                        && ref.getPath().startsWith("/")
                        && !ref.getPath().startsWith("//"))
                    back =
                            ref.getRawPath()
                                    + (ref.getRawQuery() == null ? "" : "?" + ref.getRawQuery());
            } catch (Exception ignored) {
            }
            f.addFlashAttribute("error", message);
            return "redirect:" + back;
        }
        m.addAttribute("message", message);
        return "error/operation";
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String unexpected(Exception e) {
        org.slf4j.LoggerFactory.getLogger(getClass())
                .error("Внутренняя ошибка: {}", e.getClass().getName());
        return "error/500";
    }
}
