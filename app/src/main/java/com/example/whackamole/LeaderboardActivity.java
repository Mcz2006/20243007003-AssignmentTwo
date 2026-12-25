package com.example.whackamole;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

/**
 * Displays the five best results of the session, highest score first. The rows exist in
 * the XML layout; this activity simply binds them to the data in {@link Leaderboard} and
 * hides the rows that have no player yet.
 */
public class LeaderboardActivity extends AppCompatActivity {

    private static final int NUMBER_OF_ROWS = 5;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);

        int[] rowIds = {
                R.id.row_leaderboard_1, R.id.row_leaderboard_2, R.id.row_leaderboard_3,
                R.id.row_leaderboard_4, R.id.row_leaderboard_5
        };
        int[] avatarIds = {
                R.id.iv_leaderboard_avatar1, R.id.iv_leaderboard_avatar2, R.id.iv_leaderboard_avatar3,
                R.id.iv_leaderboard_avatar4, R.id.iv_leaderboard_avatar5
        };
        int[] nameIds = {
                R.id.tv_leaderboard_name1, R.id.tv_leaderboard_name2, R.id.tv_leaderboard_name3,
                R.id.tv_leaderboard_name4, R.id.tv_leaderboard_name5
        };
        int[] scoreIds = {
                R.id.tv_leaderboard_score1, R.id.tv_leaderboard_score2, R.id.tv_leaderboard_score3,
                R.id.tv_leaderboard_score4, R.id.tv_leaderboard_score5
        };

        ArrayList<Player> players = Leaderboard.getInstance().getLeaderboard();

        for (int row = 0; row < NUMBER_OF_ROWS; row++) {
            View rowView = findViewById(rowIds[row]);
            ImageView avatarView = findViewById(avatarIds[row]);
            TextView nameView = findViewById(nameIds[row]);
            TextView scoreView = findViewById(scoreIds[row]);

            if (row < players.size()) {
                Player player = players.get(row);
                rowView.setVisibility(View.VISIBLE);
                avatarView.setImageDrawable(player.getPlayerAvatar());
                nameView.setText(getString(R.string.scored_by, player.getPlayerName()));
                scoreView.setText(String.valueOf(player.getPlayerScore()));
            } else {
                // No result for this position yet: keep the row out of the way.
                rowView.setVisibility(View.GONE);
            }
        }
    }
}
