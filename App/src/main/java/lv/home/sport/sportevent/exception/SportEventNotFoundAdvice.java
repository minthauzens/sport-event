package lv.home.sport.sportevent.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class SportEventNotFoundAdvice {
    @ExceptionHandler(SportEventNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    String sportEventNotFoundHanlder(SportEventNotFoundException ex) {
        return ex.getMessage();
    }
}
