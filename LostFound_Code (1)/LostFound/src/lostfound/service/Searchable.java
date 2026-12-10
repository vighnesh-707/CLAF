package lostfound.service;

import lostfound.model.Item;

public interface Searchable {
    boolean matches(Item item, String keyword);

    default boolean matchesAny(Item item, String... keywords) {
        for (String word : keywords) {
            if (matches(item, word)) return true;
        }
        return false;
    }

    static String clean(String text) {
        return text == null ? "" : lower(text.trim());
    }

    private static String lower(String text) {
        return text.toLowerCase();
    }
}
