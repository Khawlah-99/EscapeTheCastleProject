import java.io.File;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        Leaderboard leaderboard = new Leaderboard();

        while (true) {

            System.out.println("===== ESCAPE THE CASTLE =====");
            System.out.println("1. Start a new game");
            System.out.println("2. View leaderboard");
            System.out.println("3. Exit program");

            System.out.print("Choice> ");

            if (!input.hasNextLine()) {
                break;
            }

            String choice = input.nextLine().trim();

            if (choice.equals("3")) {

                break;

            } else if (choice.equals("2")) {

                leaderboard.displayLeaderboard();

            } else if (choice.equals("1")) {

                try {

                    System.out.print("Enter castle file> ");
                    String file = input.nextLine().trim();

                    System.out.print("Enter player name> ");
                    String name = input.nextLine().trim();

                    CastleGame game =
                            new CastleGame(new File(file), name);

                    game.showLoaded();

                    play(input, game, leaderboard);

                } catch (InvalidCastleFileException e) {

                    System.out.println(e.getMessage());
                }

            } else {

                System.out.println(
                        "Invalid choice. Please enter a number from 1 to 3.");
            }
        }

        input.close();
    }

    private static void play(Scanner input,
                             CastleGame game,
                             Leaderboard leaderboard) {

        while (!game.isWon() && !game.isLost()) {

            game.showStatus();

            System.out.println("1. Move to a connected room");
            System.out.println("2. Collect an item");
            System.out.println("3. Use an item");
            System.out.println("4. Undo");
            System.out.println("5. View inventory");
            System.out.println("6. View mission progress");
            System.out.println("7. Quit this game");

            System.out.print("Choose an action> ");

            if (!input.hasNextLine()) {
                return;
            }

            String choice = input.nextLine().trim();

            try {

                switch (choice) {

                    case "1":

                        System.out.print("Move to> ");

                        game.move(input.nextLine().trim());

                        break;

                    case "2":

                        System.out.print("Collect item> ");

                        game.collect(input.nextLine().trim());

                        break;

                    case "3":

                        System.out.print("Use item> ");

                        String id = input.nextLine().trim();

                        System.out.print("Door to> ");

                        game.useItem(id, input.nextLine().trim());

                        break;

                    case "4":

                        game.undo();

                        break;

                    case "5":

                        game.showInventory();

                        break;

                    case "6":

                        game.showMissions();

                        break;

                    case "7":

                        System.out.println("Game ended.");

                        return;

                    default:

                        System.out.println(
                                "Invalid choice. Please enter a number from 1 to 7.");
                }

            } catch (InvalidActionException e) {

                System.out.println(e.getMessage());
            }
        }

        if (game.isWon()) {

            System.out.println(
                    "Congratulations! You escaped the castle.");

            System.out.println("Missions completed: "
                    + game.getCompletedMissions() + "/"
                    + game.getMissionCount());

            System.out.println("Actions used: "
                    + game.getActionsUsed());

            System.out.println("Moves remaining: "
                    + game.getMovesRemaining());

            System.out.println("Score: " + game.getScore());

            leaderboard.addScore(
                    game.getPlayerName(), game.getScore());

        } else {

            System.out.println("You ran out of moves. Game lost.");
        }
    }
}