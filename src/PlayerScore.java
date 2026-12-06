public class PlayerScore implements Comparable<PlayerScore> {

    private final String name;
    private final int score;

    public PlayerScore(String name, int score) {
        this.name = name;
        this.score = score;
    }

    public String getName() {
        return name;
    }

    public int getScore() {
        return score;
    }

    public int compareTo(PlayerScore other) {

        if (score > other.score) {
            return -1;
        }

        if (score < other.score) {
            return 1;
        }

        return name.compareTo(other.name);
    }
}