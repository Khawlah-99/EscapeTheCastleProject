public class Action {
    final String type;
    final Room room;
    final Item item;
    final Connection connection;
    final Mission mission;

    public Action(String type, Room room, Item item,
                  Connection connection, Mission mission) {
        this.type = type;
        this.room = room;
        this.item = item;
        this.connection = connection;
        this.mission = mission;
    }
}