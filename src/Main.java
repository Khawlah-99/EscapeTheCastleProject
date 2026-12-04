import java.io.File;

public class Main {
    public static void main(String[] args) {
        File castleFile = new File("castle.txt");

        try {
            CastleLoader loader = new CastleLoader(castleFile);

            System.out.println("Castle loaded successfully!");
            System.out.println("Rooms: " + loader.getRooms().size());
            System.out.println("Items: " + loader.getItems().size());
            System.out.println("Missions: " + loader.getMissions().size());
            System.out.println("Start room: " + loader.getStartRoom().getName());
            System.out.println("Exit room: " + loader.getExitRoom().getName());
            System.out.println("Moves: " + loader.getMoves());

        }
        catch (InvalidCastleFileException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}