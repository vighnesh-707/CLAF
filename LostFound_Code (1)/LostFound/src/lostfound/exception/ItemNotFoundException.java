package lostfound.exception;

public class ItemNotFoundException extends Exception {
    public ItemNotFoundException(int id) {
        super("No item with id " + id);
    }
}
