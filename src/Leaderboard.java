public class Leaderboard {

    private class ScoreNode {
        PlayerScore data;
        ScoreNode left, right;

        ScoreNode(PlayerScore data) {
            this.data = data;
        }
    }

    private ScoreNode root;
    private int position, rank, previousScore;

    public void addScore(String playerName, int score) {
        root = insert(root, new PlayerScore(playerName, score));
    }

    private ScoreNode insert(ScoreNode node, PlayerScore data) {

        if (node == null) {
            return new ScoreNode(data);
        }

        if (data.compareTo(node.data) < 0) {
            node.left = insert(node.left, data);
        } else {
            node.right = insert(node.right, data);
        }

        return node;
    }

    public void displayLeaderboard() {

        if (root == null) {
            System.out.println("Leaderboard is empty.");
            return;
        }

        position = 0;

        System.out.println("Rank\tName\tScore");

        display(root);
    }

    private void display(ScoreNode node) {

        if (node == null) {
            return;
        }

        display(node.left);

        position++;

        int score = node.data.getScore();

        if (position == 1 || score != previousScore) {
            rank = position;
        }

        System.out.println(rank + "\t"
                + node.data.getName() + "\t" + score);

        previousScore = score;

        display(node.right);
    }
}