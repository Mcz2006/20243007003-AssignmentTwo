package com.example.whackamole;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

/**
 * Shown when the countdown finishes: the player sees their score, enters a name, picks an
 * avatar colour and submits the result to the {@link Leaderboard}.
 */
public class PlayerActivity extends AppCompatActivity {

    /** Intent extra used by {@link GameLogic} to pass the score that was reached. */
    public static final String EXTRA_FINAL_SCORE = "com.example.whackamole.extra.FINAL_SCORE";

    private TextView tv_playerscore;
    private EditText et_playername;
    private RadioGroup rg_avatar;
    private int finalScore;
    private Leaderboard leaderboardInstance;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);

        tv_playerscore = findViewById(R.id.tv_playerscore);
        et_playername = findViewById(R.id.et_playername);
        rg_avatar = findViewById(R.id.rg_avatar);

        finalScore = getIntent().getIntExtra(EXTRA_FINAL_SCORE, 0);
        tv_playerscore.setText("Score: " + finalScore);

        leaderboardInstance = Leaderboard.getInstance();
    }

    /**
     * "Submit" button click handler (see activity_player.xml). Validates the name and the
     * avatar colour, stores the result and opens the leaderboard.
     */
    public void onClickSubmit(View view) {
        String playerName = et_playername.getText().toString().trim();
        if (playerName.isEmpty()) {
            Toast.makeText(this, R.string.name_required, Toast.LENGTH_SHORT).show();
            return;
        }

        int checkedId = rg_avatar.getCheckedRadioButtonId();
        if (checkedId == View.NO_ID) {
            Toast.makeText(this, R.string.avatar_required, Toast.LENGTH_SHORT).show();
            return;
        }

        RadioButton selected = findViewById(checkedId);
        String colour = selected.getText().toString();

        leaderboardInstance.updateLeaderboard(new Player(playerName, avatarFor(colour), finalScore));

        startActivity(new Intent(this, LeaderboardActivity.class));
        // PlayerActivity is noHistory, but finishing explicitly keeps the back stack
        // Main -> Leaderboard exactly as shown in the state diagram.
        finish();
    }

    /**
     * Maps the text of the selected radio button to the matching mole avatar.
     */
    private Drawable avatarFor(String colour) {
        int drawableId;
        switch (colour) {
            case "Blue":
                drawableId = R.drawable.img_blue_mole;
                break;
            case "Orange":
                drawableId = R.drawable.img_orange_mole;
                break;
            case "Green":
                drawableId = R.drawable.img_green_mole;
                break;
            case "Purple":
                drawableId = R.drawable.img_purple_mole;
                break;
            case "Pink":
                drawableId = R.drawable.img_pink_mole;
                break;
            case "Grey":
            default:
                drawableId = R.drawable.img_grey_mole;
                break;
        }
        return ContextCompat.getDrawable(this, drawableId);
    }
}
