public class Item {
    private String id;
    private String name;
    private Room location;

    public Item(String id, String name, Room location) {
        this.id = id;
        this.name = name;
        this.location = location;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Room getLocation() {
        return location;
    }

    public void setLocation(Room location) {
        this.location = location;
    }

    @Override
    public String toString() {
        return id + " - " + name;
    }
}
