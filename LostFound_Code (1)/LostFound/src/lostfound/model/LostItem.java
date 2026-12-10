package lostfound.model;

public class LostItem extends Item {
    public LostItem(String name, Category category, String place, String contact) {
        super(name, category, place, contact);
    }

    @Override
    public String getType() {
        return "LOST";
    }
}
