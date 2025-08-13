package lv.home.sport.sportevent.exception;

public class SportEventNotFoundException extends RuntimeException {
    public SportEventNotFoundException() {
        super("Sport event not found!");
    }
}
