package lv.home.sport.sportevent.exception;

public class SportEventInvalidStatusChangeException extends RuntimeException {
    public SportEventInvalidStatusChangeException(String message) {
        super("Invalid Sport event status change: " + message);
    }
}
