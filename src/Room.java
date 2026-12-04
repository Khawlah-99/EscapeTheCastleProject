public class Room {
    private String name;
    private MyLinkedList<Connection> connections;
    private MyLinkedList<Item> items;

    public Room(String name) {
        this.name = name;
        this.connections = new MyLinkedList<>();
        this.items = new MyLinkedList<>();
    }

    public String getName() {
        return name;
    }

    public void addConnection(Connection connection) {
        connections.add(connection);
    }

    public void addItem(Item item) {
        items.add(item);
    }

    public MyLinkedList<Connection> getConnections() {
        return connections;
    }

    public MyLinkedList<Item> getItems() {
        return items;
    }

    public Connection getConnectionTo(Room targetRoom) {
        for (int i = 0; i < connections.size(); i++) {
            Connection connection = connections.get(i);

            if (connection.getOtherRoom(this) == targetRoom) {
                return connection;
            }
        }

        return null;
    }

    public Item findItem(String itemId) {
        for (int i = 0; i < items.size(); i++) {
            Item item = items.get(i);

            if (item.getId().equals(itemId)) {
                return item;
            }
        }

        return null;
    }

    public void removeItem(Item item) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i) == item) {
                items.remove(i);
                return;
            }
        }
    }

    @Override
    public String toString() {
        return name;
    }
}


