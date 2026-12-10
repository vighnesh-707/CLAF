package lostfound.model;

public class FoundItem extends Item {
    public FoundItem(String name, Category category, String place, String contact) {
        super(name, category, place, contact);
    }

    @Override
    public String getType() {
        return "FOUND";
    }
}
