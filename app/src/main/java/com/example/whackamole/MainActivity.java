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
     * "Play Game" button click handler (see activity_main.xml). Android's onClick
     * attribute requires the View parameter even though it is not used here.
     */
    public void onClickPlay(View view) {
        startActivity(new Intent(this, GameActivity.class));
    }

    /**
     * "Leaderboard" button click handler (see activity_main.xml).
     */
    public void onClickLeaderboard(View view) {
        startActivity(new Intent(this, LeaderboardActivity.class));
    }
}
