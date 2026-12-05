import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

public class CastleLoader {
    private MyLinkedList<Room> rooms;
    private MyLinkedList<Item> items;
    private MyLinkedList<Mission> missions;
    private Room startRoom;
    private Room exitRoom;
    private int moves;

    public CastleLoader(File castleFile)
            throws InvalidCastleFileException {

        rooms = new MyLinkedList<>();
        items = new MyLinkedList<>();
        missions = new MyLinkedList<>();

        loadFile(castleFile);

        if (startRoom == null) {
            throw new InvalidCastleFileException(
                    "Missing or invalid START room.");
        }

        if (exitRoom == null) {
            throw new InvalidCastleFileException(
                    "Missing or invalid EXIT room.");
        }

        if (missions.isEmpty()) {
            throw new InvalidCastleFileException(
                    "No missions found.");
        }

        if (moves <= 0) {
            throw new InvalidCastleFileException(
                    "Missing or invalid move budget.");
        }

        validateCastle();
    }

    private void loadFile(File castleFile)
            throws InvalidCastleFileException {

        try (BufferedReader reader =
                     new BufferedReader(new FileReader(castleFile))) {

            String line;

            while ((line = reader.readLine()) != null) {
                line = line.trim();

                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                String[] parts = line.split(",", -1);

                for (int i = 0; i < parts.length; i++) {

                    parts[i] = parts[i].trim();

                    if (parts[i].isEmpty()) {
                        throw new InvalidCastleFileException("Empty field in castle file.");
                    }
                }
                processLine(parts);
            }

        } catch (IOException e) {
            throw new InvalidCastleFileException(
                    "Could not read castle file."
            );
        }
    }

    private void processLine(String[] parts)
            throws InvalidCastleFileException {

        if (parts[0].equals("ROOM")) {

            if (parts.length != 2 || parts[1].isEmpty()) {
                throw new InvalidCastleFileException("Invalid ROOM line.");
            }

            if (findRoom(parts[1]) != null) {
                throw new InvalidCastleFileException("Duplicate room: " + parts[1]);
            }

            rooms.add(new Room(parts[1]));
        }

        else if (parts[0].equals("CONNECT")) {
            if (parts.length != 3 && parts.length != 4) {
                throw new InvalidCastleFileException(
                        "Invalid CONNECT line."
                );
            }

            Room roomA = findRoom(parts[1]);
            Room roomB = findRoom(parts[2]);

            if (roomA == null || roomB == null) {
                throw new InvalidCastleFileException(
                        "Connection refers to an unknown room."
                );
            }

            Connection connection;

            if (parts.length == 3) {
                connection = new Connection(roomA, roomB);
            } else {
                connection = new Connection(
                        roomA, roomB, parts[3]
                );
            }

            roomA.addConnection(connection);
            roomB.addConnection(connection);
        }

        else if (parts[0].equals("ITEM")) {

            if (parts.length != 4) {
                throw new InvalidCastleFileException(
                        "Invalid ITEM line.");
            }

            if (findItem(parts[1]) != null) {
                throw new InvalidCastleFileException(
                        "Duplicate item ID: " + parts[1]);
            }

            Room location = findRoom(parts[3]);

            if (location == null) {
                throw new InvalidCastleFileException(
                        "Item refers to an unknown room.");
            }

            Item item = new Item(
                    parts[1], parts[2], location);

            items.add(item);
            location.addItem(item);
        }

        else if (parts[0].equals("MISSION")) {

            if (parts.length != 3) {
                throw new InvalidCastleFileException(
                        "Invalid MISSION line.");
            }

            if (!parts[1].equals("COLLECT")
                    && !parts[1].equals("REACH")) {

                throw new InvalidCastleFileException(
                        "Invalid mission type.");
            }

            missions.add(new Mission(parts[1], parts[2]));
        }

        else if (parts[0].equals("START")) {

            if (parts.length != 2) {
                throw new InvalidCastleFileException(
                        "Invalid START line.");
            }

            startRoom = findRoom(parts[1]);

            if (startRoom == null) {
                throw new InvalidCastleFileException(
                        "Unknown START room.");
            }
        }

        else if (parts[0].equals("MOVES")) {

            if (parts.length != 2) {
                throw new InvalidCastleFileException("Invalid MOVES line.");
            }

            try {
                moves = Integer.parseInt(parts[1]);
            } catch (NumberFormatException e) {
                throw new InvalidCastleFileException("MOVES must be a number.");
            }

            if (moves <= 0) {
                throw new InvalidCastleFileException("MOVES must be greater than zero.");
            }
        }

        else if (parts[0].equals("EXIT")) {

            if (parts.length != 2) {
                throw new InvalidCastleFileException(
                        "Invalid EXIT line.");
            }

            exitRoom = findRoom(parts[1]);

            if (exitRoom == null) {
                throw new InvalidCastleFileException(
                        "Unknown EXIT room.");
            }
        }

        else {
            throw new InvalidCastleFileException("Unknown line type: " + parts[0]
            );
        }
    }

    private Room findRoom(String roomName) {
        for (int i = 0; i < rooms.size(); i++) {
            if (rooms.get(i).getName().equals(roomName)) {
                return rooms.get(i);
            }
        }

        return null;
    }
    private Item findItem(String itemId) {

        for (int i = 0; i < items.size(); i++) {

            Item item = items.get(i);

            if (item.getId().equals(itemId)) {
                return item;
            }
        }

        return null;
    }

    private void validateCastle()
            throws InvalidCastleFileException {

        // Validate locked doors
        for (int i = 0; i < rooms.size(); i++) {

            Room room = rooms.get(i);

            MyLinkedList<Connection> connections =
                    room.getConnections();

            for (int j = 0; j < connections.size(); j++) {

                Connection connection = connections.get(j);

                if (connection.isLocked()
                        && findItem(connection.getRequiredItemId()) == null) {

                    throw new InvalidCastleFileException(
                            "Door requires an unknown item.");
                }
            }
        }

        // Validate mission targets
        for (int i = 0; i < missions.size(); i++) {

            Mission mission = missions.get(i);

            if (mission.getType().equals("COLLECT")) {

                if (findItem(mission.getTarget()) == null) {
                    throw new InvalidCastleFileException(
                            "Mission refers to an unknown item.");
                }

            } else if (mission.getType().equals("REACH")) {

                if (findRoom(mission.getTarget()) == null) {
                    throw new InvalidCastleFileException(
                            "Mission refers to an unknown room.");
                }
            }
        }

        // Validate the final mission
        Mission lastMission = missions.get(missions.size() - 1);

        if (!lastMission.getType().equals("REACH")
                || !lastMission.getTarget().equals(exitRoom.getName())) {

            throw new InvalidCastleFileException(
                    "The final mission must reach the exit room.");
        }
    }

    public MyLinkedList<Room> getRooms() {
        return rooms;
    }

    public MyLinkedList<Item> getItems() {
        return items;
    }

    public MyLinkedList<Mission> getMissions() {
        return missions;
    }

    public Room getStartRoom() {
        return startRoom;
    }

    public Room getExitRoom() {
        return exitRoom;
    }

    public int getMoves() {
        return moves;
    }
}
