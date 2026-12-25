package com.example.whackamole;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

/**
 * The main menu of the application. From here the player can either start a new
 * game ({@link GameActivity}) or open the {@link LeaderboardActivity}.
 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
    }

    /**
     * "Play Game" button click handler (see activity_main.xml).
     */
    public void onClickPlay() {
        startActivity(new Intent(this, GameActivity.class));
    }

    /**
     * "Leaderboard" button click handler (see activity_main.xml).
     */
    public void onClickLeaderboard() {
        startActivity(new Intent(this, LeaderboardActivity.class));
    }
}
