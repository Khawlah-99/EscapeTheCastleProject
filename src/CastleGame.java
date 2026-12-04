import java.io.File;

public class CastleGame {

    private final CastleLoader loader;
    private final String playerName;

    private Room currentRoom;
    private int moves;
    private boolean won;

    private final MyLinkedList<Item> inventory = new MyLinkedList<>();
    private final MyStack<Action> history = new MyStack<>();

    private final Mission[] missions;
    private int currentMissionIndex;

    // Initialization
    public CastleGame(File castleFile, String playerName)
            throws InvalidCastleFileException {

        try {
            loader = new CastleLoader(castleFile);
        } catch (RuntimeException e) {
            throw new InvalidCastleFileException(
                    "Invalid castle file: " + e.getMessage());
        }

        this.playerName = playerName;
        currentRoom = loader.getStartRoom();
        moves = loader.getMoves();

        if (currentRoom == null || loader.getExitRoom() == null
                || moves <= 0 || loader.getMissions().isEmpty()) {

            throw new InvalidCastleFileException(
                    "Missing start, exit, missions or valid move budget.");
        }

        missions = new Mission[loader.getMissions().size()];

        for (int i = 0; i < missions.length; i++) {
            missions[i] = loader.getMissions().get(i);
        }
    }

    // Return the current active mission
    private Mission activeMission() {

        if (currentMissionIndex < missions.length) {
            return missions[currentMissionIndex];
        }

        return null;
    }

    // Complete the active mission
    private void complete(Mission mission) {

        if (mission != null) {
            mission.complete();
            currentMissionIndex++;
        }
    }

    // Check if the game is still running
    private void checkRunning() throws InvalidActionException {

        if (isWon() || isLost()) {
            throw new InvalidActionException("Game has ended.");
        }
    }

    // Find a connection to a room
    private Connection connectionTo(String name)
            throws InvalidActionException {

        MyLinkedList<Connection> list =
                currentRoom.getConnections();

        for (int i = 0; i < list.size(); i++) {

            Connection c = list.get(i);

            if (c.getOtherRoom(currentRoom).getName().equals(name)) {
                return c;
            }
        }

        throw new InvalidActionException(
                name + " is not connected to "
                        + currentRoom.getName() + ".");
    }

    // Find an item in the inventory
    private int inventoryIndex(String id) {

        for (int i = 0; i < inventory.size(); i++) {

            if (inventory.get(i).getId().equals(id)) {
                return i;
            }
        }

        return -1;
    }

    // Move to a connected room
    public void move(String roomName)
            throws InvalidActionException {

        checkRunning();

        Connection c = connectionTo(roomName);

        if (c.isLocked()) {
            throw new InvalidActionException("Door is locked.");
        }

        Room next = c.getOtherRoom(currentRoom);
        Mission active = activeMission();

        boolean matches = active != null
                && active.getType().equals("REACH")
                && active.getTarget().equals(roomName);

        if (next == loader.getExitRoom()
                && !(matches
                && currentMissionIndex == missions.length - 1)) {

            throw new InvalidActionException(
                    "Complete earlier missions first.");
        }

        Mission completed = matches ? active : null;

        history.push(new Action(
                "MOVE", currentRoom, null, null, completed));

        currentRoom = next;

        complete(completed);

        moves--;

        if (currentRoom == loader.getExitRoom()) {
            won = true;
        }
    }

    // Collect an item
    public void collect(String itemId)
            throws InvalidActionException {

        checkRunning();

        Item item = currentRoom.findItem(itemId);

        if (item == null) {
            throw new InvalidActionException(
                    "Item is not in this room.");
        }

        Mission target = null;

        for (Mission m : missions) {

            if (m.getType().equals("COLLECT")
                    && m.getTarget().equals(itemId)) {

                target = m;
                break;
            }
        }

        if (target != null && target != activeMission()) {

            throw new InvalidActionException(
                    "Current mission: " + activeMission());
        }

        currentRoom.removeItem(item);

        item.setLocation(null);

        inventory.add(item);

        complete(target);

        history.push(new Action(
                "COLLECT", currentRoom, item, null, target));

        moves--;
    }

    // Use an item to unlock a door
    public void useItem(String itemId, String roomName)
            throws InvalidActionException {

        checkRunning();

        int index = inventoryIndex(itemId);

        if (index == -1) {
            throw new InvalidActionException(
                    "You do not have item " + itemId + ".");
        }

        Connection c = connectionTo(roomName);

        if (!c.isLocked()) {
            throw new InvalidActionException(
                    "Door is already unlocked.");
        }

        if (!itemId.equals(c.getRequiredItemId())) {
            throw new InvalidActionException(
                    "Wrong item for this door.");
        }

        Item item = inventory.remove(index);

        c.unlock();

        history.push(new Action(
                "UNLOCK", currentRoom, item, c, null));

        moves--;
    }

    // Undo the last successful action
    public void undo() throws InvalidActionException {

        checkRunning();

        if (history.isEmpty()) {
            throw new InvalidActionException("Nothing to undo");
        }

        Action a = history.pop();

        if (a.type.equals("MOVE")) {

            currentRoom = a.room;

        } else if (a.type.equals("COLLECT")) {

            inventory.remove(inventoryIndex(a.item.getId()));

            a.room.addItem(a.item);

            a.item.setLocation(a.room);

        } else if (a.type.equals("UNLOCK")) {

            a.connection.lock();

            inventory.add(a.item);
        }

        if (a.mission != null) {

            a.mission.undoComplete();

            currentMissionIndex--;
        }

        moves--;
    }

    // Display the inventory
    public void showInventory() {

        System.out.print("Inventory: ");

        if (inventory.isEmpty()) {
            System.out.print("empty");
        }

        for (int i = 0; i < inventory.size(); i++) {
            System.out.print(inventory.get(i) + "; ");
        }

        System.out.println();
    }

    // Display mission progress
    public void showMissions() {

        for (int i = 0; i < missions.length; i++) {

            String status;

            if (i < currentMissionIndex) {
                status = "Completed";
            } else if (i == currentMissionIndex) {
                status = "Active";
            } else {
                status = "Pending";
            }

            System.out.println(status + ": "
                    + missions[i].getType() + " "
                    + missions[i].getTarget());
        }
    }

    // Display the current game status
    public void showStatus() {

        System.out.println("Location: "
                + currentRoom.getName());

        System.out.println("Moves remaining: " + moves);

        showInventory();

        System.out.println("Current mission: "
                + activeMission());

        System.out.println("Connected rooms:");

        MyLinkedList<Connection> list =
                currentRoom.getConnections();

        for (int i = 0; i < list.size(); i++) {

            Connection c = list.get(i);

            System.out.println(" - "
                    + c.getOtherRoom(currentRoom).getName()
                    + (c.isLocked() ? " [LOCKED]" : ""));
        }

        System.out.println("Items in room:");

        for (int i = 0; i < currentRoom.getItems().size(); i++) {

            System.out.println(" - "
                    + currentRoom.getItems().get(i));
        }
    }

    // Check if the player won
    public boolean isWon() {
        return won;
    }

    // Check if the player lost
    public boolean isLost() {
        return !won && moves == 0;
    }

    // Calculate the score
    public int getScore() {

        if (!won) {
            return 0;
        }

        int score = moves;

        for (int i = 0; i < inventory.size(); i++) {

            if (inventory.get(i).getName()
                    .toLowerCase().contains("coin")) {

                score += 10;
            }
        }

        return score;
    }

    public String getPlayerName() {
        return playerName;
    }

    public int getMovesRemaining() {
        return moves;
    }

    public int getActionsUsed() {
        return loader.getMoves() - moves;
    }

    public int getCompletedMissions() {
        return currentMissionIndex;
    }

    public int getMissionCount() {
        return missions.length;
    }

    public void showLoaded() {

        System.out.println("Castle loaded successfully: "
                + loader.getRooms().size() + " rooms, "
                + loader.getItems().size() + " items, "
                + missions.length + " missions.");
    }
}