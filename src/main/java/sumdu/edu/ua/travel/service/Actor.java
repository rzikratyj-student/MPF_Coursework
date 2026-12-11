package sumdu.edu.ua.travel.service;

public record Actor(Long id, String username, boolean admin) {

    public static final Actor GUEST = new Actor(null, null, false);

    public boolean isGuest() {
        return id == null;
    }
}
