package com.example.whackamole;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

/**
 * Singleton that keeps the top five scores for the whole application session.
 * PlayerActivity writes a new result into it and LeaderboardActivity reads it back,
 * so the two activities share exactly one list of results.
 */
public class Leaderboard {

    /** The single instance of the leaderboard (singleton design pattern). */
    private static Leaderboard leaderboardInstance;

    /** Only the five best results are kept. */
    private static final int MAX_LEADERBOARD_SIZE = 5;

    private final ArrayList<Player> leaderboard;

    /**
     * Private constructor: the only way to obtain a leaderboard is {@link #getInstance()},
     * which guarantees that every activity sees the same results.
     */
    private Leaderboard() {
        leaderboard = new ArrayList<>();
    }

    /**
     * @return the one and only leaderboard instance, created on first use.
     */
    public static Leaderboard getInstance() {
        if (leaderboardInstance == null) {
            leaderboardInstance = new Leaderboard();
        }
        return leaderboardInstance;
    }

    /**
     * Adds a finished game to the leaderboard, re-sorts it from the highest score to the
     * lowest and drops anything below the top five.
     */
    public void updateLeaderboard(Player newPlayer) {
        leaderboard.add(newPlayer);
        Collections.sort(leaderboard, new Comparator<Player>() {
            @Override
            public int compare(Player first, Player second) {
                return Integer.compare(second.getPlayerScore(), first.getPlayerScore());
            }
        });

        while (leaderboard.size() > MAX_LEADERBOARD_SIZE) {
            leaderboard.remove(leaderboard.size() - 1);
        }
    }

    /**
     * @return the current high scores, best first (never longer than five entries).
     */
    public ArrayList<Player> getLeaderboard() {
        return leaderboard;
    }
}
