package lv.home.sport.sportevent.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class SportEventInvalidStatusChangeAdvice {
    @ExceptionHandler(SportEventInvalidStatusChangeException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    String sportEventInvalidStatusChangeHandler(SportEventInvalidStatusChangeException ex) {
        return ex.getMessage();
    }
}
