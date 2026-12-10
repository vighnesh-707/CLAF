package lostfound.thread;

import java.util.ArrayList;
import java.util.List;
import lostfound.model.FoundItem;
import lostfound.model.Item;
import lostfound.service.ItemService;

// Each thread looks for found items that could match ONE lost item
public class MatchFinder extends Thread {
    private final Item lost;
    private final ItemService service;
    private final List<Item> matches = new ArrayList<>();

    public MatchFinder(Item lost, ItemService service) {
        super("matcher-" + lost.getId());
        this.lost = lost;
        this.service = service;
    }

    @Override
    public void run() {
        String[] words = lost.getName().trim().split("\\s+");
        for (Item item : service.search(lost.getCategory())) {
            if (item instanceof FoundItem && !item.isReturned()
                    && service.matchesAny(item, words)) {
                matches.add(item);
            }
        }
    }

    public Item getLost()          { return lost; }
    public List<Item> getMatches() { return matches; }
}
