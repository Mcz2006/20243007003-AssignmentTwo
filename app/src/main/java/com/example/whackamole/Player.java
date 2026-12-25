package com.example.whackamole;

import android.graphics.drawable.Drawable;

/**
 * A completed game result: the name the player typed, the avatar colour they chose and
 * the score they reached. Instances are immutable once the game is over.
 */
public class Player {

    private final String playerName;
    private final Drawable playerAvatar;
    private final int playerScore;

    /**
     * @param playerName   the name entered on the PlayerActivity screen
     * @param playerAvatar the mole avatar that matches the chosen colour
     * @param playerScore  the score reached during the game
     */
    public Player(String playerName, Drawable playerAvatar, int playerScore) {
        this.playerName = playerName;
        this.playerAvatar = playerAvatar;
        this.playerScore = playerScore;
    }

    public String getPlayerName() {
        return playerName;
    }

    public Drawable getPlayerAvatar() {
        return playerAvatar;
    }

    public int getPlayerScore() {
        return playerScore;
    }
}
