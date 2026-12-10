package lostfound.model;

public abstract class Item {
    private static int nextId = 1;      // shared by all items

    private final int id;               // cannot change once set
    private final String name;
    private final String place;
    private final String contact;
    private final Category category;
    private boolean returned;

    protected Item(String name, Category category, String place, String contact) {
        this.id = nextId++;
        this.name = name;
        this.category = category;
        this.place = place;
        this.contact = contact;
    }

    public abstract String getType();   // each subclass answers differently

    public int getId()            { return id; }
    public String getName()       { return name; }
    public String getPlace()      { return place; }
    public String getContact()    { return contact; }
    public Category getCategory() { return category; }
    public boolean isReturned()   { return returned; }
    public void markReturned()    { returned = true; }
}
