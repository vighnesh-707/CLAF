package lostfound.service;

import java.util.ArrayList;
import java.util.List;
import lostfound.exception.InvalidItemException;
import lostfound.exception.ItemNotFoundException;
import lostfound.model.Category;
import lostfound.model.FoundItem;
import lostfound.model.Item;
import lostfound.model.LostItem;

public class ItemService implements Searchable {
    private final Repository<Integer, Item> repo = new Repository<>();

    public Item add(String type, String name, String category, String place, String contact)
            throws InvalidItemException {
        if (Searchable.clean(name).isEmpty() || Searchable.clean(place).isEmpty()
                || Searchable.clean(contact).isEmpty()) {
            throw new InvalidItemException("Name, place and contact are required");
        }

        Category cat;
        try {
            cat = Category.valueOf(category);
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new InvalidItemException("Unknown category", e);
        }

        Item item;                      // parent reference, child object
        switch (type) {
            case "LOST":
                item = new LostItem(name, cat, place, contact);
                break;
            case "FOUND":
                item = new FoundItem(name, cat, place, contact);
                break;
            default:
                throw new InvalidItemException("Type must be LOST or FOUND");
        }

        repo.save(item.getId(), item);  // int is autoboxed to Integer
        return item;
    }

    @Override
    public boolean matches(Item item, String keyword) {
        String key = Searchable.clean(keyword);
        return Searchable.clean(item.getName()).contains(key)
                || Searchable.clean(item.getPlace()).contains(key);
    }

    public List<Item> search(String keyword) {
        var result = new ArrayList<Item>();
        for (var item : repo.findAll()) {
            if (matches(item, keyword)) result.add(item);
        }
        return result;
    }

    // Overloaded: same method name, different parameters
    public List<Item> search(Category category) {
        var result = new ArrayList<Item>();
        for (var item : repo.findAll()) {
            if (item.getCategory() == category) result.add(item);
        }
        return result;
    }

    public List<Item> all() {
        return repo.findAll();
    }

    public void markReturned(int id) throws ItemNotFoundException {
        Item item = repo.find(id);
        if (item == null) throw new ItemNotFoundException(id);
        item.markReturned();
    }
}
