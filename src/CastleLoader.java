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

                String[] parts = line.split(",");

                for (int i = 0; i < parts.length; i++) {
                    parts[i] = parts[i].trim();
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
            if (parts.length != 2) {
                throw new InvalidCastleFileException(
                        "Invalid ROOM line."
                );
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
                        "Invalid ITEM line."
                );
            }

            Room location = findRoom(parts[3]);

            if (location == null) {
                throw new InvalidCastleFileException(
                        "Item refers to an unknown room."
                );
            }

            Item item = new Item(
                    parts[1], parts[2], location
            );

            items.add(item);
            location.addItem(item);
        }

        else if (parts[0].equals("MISSION")) {
            if (parts.length != 3) {
                throw new InvalidCastleFileException(
                        "Invalid MISSION line."
                );
            }

            missions.add(new Mission(parts[1], parts[2]));
        }

        else if (parts[0].equals("START")) {
            startRoom = findRoom(parts[1]);
        }

        else if (parts[0].equals("MOVES")) {
            moves = Integer.parseInt(parts[1]);
        }

        else if (parts[0].equals("EXIT")) {
            exitRoom = findRoom(parts[1]);
        }

        else {
            throw new InvalidCastleFileException(
                    "Unknown line type: " + parts[0]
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
