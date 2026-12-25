package com.example.whackamole;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

/**
 * The game screen. This activity only builds the view references and delegates all of
 * the game rules to {@link GameLogic}, exactly as shown in the UML class diagram
 * (GameActivity has a single GameLogic attribute).
 */
public class GameActivity extends AppCompatActivity {

    private GameLogic gameLogic;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        // Collect the nine mole holes in reading order, so index 0 is the hole in the
        // top-left corner and index 8 the one in the bottom-right corner.
        int[] moleViewIds = {
                R.id.iv_without_mole_01, R.id.iv_without_mole_02, R.id.iv_without_mole_03,
                R.id.iv_without_mole_04, R.id.iv_without_mole_05, R.id.iv_without_mole_06,
                R.id.iv_without_mole_07, R.id.iv_without_mole_08, R.id.iv_without_mole_09
        };

        ArrayList<ImageView> moleViews = new ArrayList<>(moleViewIds.length);
        for (int id : moleViewIds) {
            moleViews.add(findViewById(id));
        }

        TextView scoreText = findViewById(R.id.tv_score_text);
        TextView timerText = findViewById(R.id.tv_timer_text);

        gameLogic = new GameLogic(this, moleViews, scoreText, timerText);
        gameLogic.startGame();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Make sure no handler callback or timer outlives the activity.
        if (gameLogic != null) {
            gameLogic.stopMoleLoop();
        }
    }
}
