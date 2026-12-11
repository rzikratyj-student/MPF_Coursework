package sumdu.edu.ua.travel.service;

public class VersionConflictException extends RuntimeException {

    private final Object id;

    public VersionConflictException(String message, Object id) {
        super(message);
        this.id = id;
    }

    public Object getId() {
        return id;
    }
}
