public class Connection {
    private Room roomA;
    private Room roomB;
    private boolean locked;
    private String requiredItemId;

    public Connection(Room roomA, Room roomB) {
        this.roomA = roomA;
        this.roomB = roomB;
        this.locked = false;
        this.requiredItemId = null;
    }

    public Connection(Room roomA, Room roomB, String requiredItemId) {
        this.roomA = roomA;
        this.roomB = roomB;
        this.locked = true;
        this.requiredItemId = requiredItemId;
    }

    public boolean connects(Room room1, Room room2) {
        return (roomA == room1 && roomB == room2) || (roomA == room2 && roomB == room1);
    }

    public Room getOtherRoom(Room currentRoom) {
        if (currentRoom == roomA) {
            return roomB;
        } else if (currentRoom == roomB) {
            return roomA;
        }

        return null;
    }

    public boolean isLocked() {
        return locked;
    }

    public String getRequiredItemId() {
        return requiredItemId;
    }

    public void unlock() {
        locked = false;
    }

    public void lock() {
        locked = true;
    }

    public Room getRoomA() {
        return roomA;
    }

    public Room getRoomB() {
        return roomB;
    }
}
