package com.example.whackamole;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Random;

/**
 * Contains all of the Whack-a-Mole game rules: the mole loop, the countdown timer, the
 * score and the transition to the PlayerActivity when the time is up.
 *
 * <p>GameActivity only builds the views and hands them to this class, which keeps the
 * activity free of game logic (and makes the logic easy to test and reason about).</p>
 */
public class GameLogic {

    /** How long a mole stays visible, in milliseconds. */
    private static final long MOLE_DISPLAY_TIME = 700;

    /** Pause between two moles, in milliseconds. */
    private static final long MOLE_GAP_TIME = 250;

    /** Total length of a game, in milliseconds (30 seconds). */
    private static final long GAME_DURATION = 30000;

    /** Delay of one timer tick, in milliseconds. */
    private static final long TIMER_INTERVAL = 1000;

    private final Context context;
    private final ArrayList<Mole> moles;
    private final TextView scoreText;
    private final TextView timerText;
    private final Random random;
    private final Handler moleHandler;

    private Runnable moleRunnable;
    private CountDownTimer gameTimer;
    private int currentScore;
    private int timeRemaining;
    private int currentMoleIndex;
    private boolean isGameRunning;
    private boolean isMoleUp;

    /**
     * @param context   the activity that owns the game, used to launch PlayerActivity
     * @param moleViews the nine mole hole ImageViews, in grid order
     * @param scoreText TextView that displays the score
     * @param timerText TextView that displays the remaining time
     */
    public GameLogic(Context context, ArrayList<ImageView> moleViews, TextView scoreText, TextView timerText) {
        this.context = context;
        this.scoreText = scoreText;
        this.timerText = timerText;
        this.random = new Random();
        this.moleHandler = new Handler(Looper.getMainLooper());
        this.currentMoleIndex = -1;
        this.currentScore = 0;
        this.timeRemaining = (int) (GAME_DURATION / TIMER_INTERVAL);
        this.isGameRunning = false;

        this.moles = new ArrayList<>(moleViews.size());
        for (int i = 0; i < moleViews.size(); i++) {
            final Mole mole = new Mole(i, moleViews.get(i));
            mole.getImageView().setOnClickListener(view -> onMoleTapped(mole.getIndex()));
            moles.add(mole);
        }
    }

    /**
     * Resets the score and timer and starts a brand new game.
     */
    public void startGame() {
        // Never run two loops or two timers at the same time.
        stopMoleLoop();

        currentScore = 0;
        currentMoleIndex = -1;
        timeRemaining = (int) (GAME_DURATION / TIMER_INTERVAL);
        isGameRunning = true;

        hideMole();
        updateScoreText();
        timerText.setText("Timer: " + timeRemaining);

        startTimer();
        startMoleLoop();
    }

    /**
     * Runs the 30 second countdown. Every tick updates the timer text; when the countdown
     * finishes the game is over.
     */
    public void startTimer() {
        if (gameTimer != null) {
            gameTimer.cancel();
        }

        gameTimer = new CountDownTimer(GAME_DURATION, TIMER_INTERVAL) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeRemaining = (int) (millisUntilFinished / TIMER_INTERVAL);
                timerText.setText("Timer: " + timeRemaining);
            }

            @Override
            public void onFinish() {
                timeRemaining = 0;
                timerText.setText("Timer: 0");
                endGame();
            }
        };
        gameTimer.start();
    }

    /**
     * Starts the mole loop. A Handler is used instead of a Thread or a Timer so that the
     * work is posted back onto the UI thread without blocking the application.
     */
    public void startMoleLoop() {
        moleRunnable = new Runnable() {
            @Override
            public void run() {
                if (!isGameRunning) {
                    return;
                }

                if (isMoleUp) {
                    // The mole has been visible long enough: it escapes back into its hole
                    // and the player gets a short break before the next one appears.
                    hideMole();
                    moleHandler.postDelayed(this, MOLE_GAP_TIME);
                } else {
                    showMole(nextMoleIndex());
                    moleHandler.postDelayed(this, MOLE_DISPLAY_TIME);
                }
            }
        };
        moleHandler.postDelayed(moleRunnable, MOLE_GAP_TIME);
    }

    /**
     * Removes any pending mole callback and cancels the countdown. Called when the game
     * ends and when the activity is destroyed, so nothing keeps running in the background.
     */
    public void stopMoleLoop() {
        if (moleRunnable != null) {
            moleHandler.removeCallbacks(moleRunnable);
            moleRunnable = null;
        }
        if (gameTimer != null) {
            gameTimer.cancel();
            gameTimer = null;
        }
    }

    /**
     * Pops the mole out of the given hole.
     *
     * @param index the hole (0 to 8) the mole should appear in
     */
    public void showMole(int index) {
        if (index < 0 || index >= moles.size()) {
            return;
        }
        moles.get(index).setVisible(true);
        currentMoleIndex = index;
        isMoleUp = true;
    }

    /**
     * Puts the current mole back into its hole (if there is one).
     */
    public void hideMole() {
        if (currentMoleIndex >= 0 && currentMoleIndex < moles.size()) {
            moles.get(currentMoleIndex).setVisible(false);
        }
        currentMoleIndex = -1;
        isMoleUp = false;
    }

    /**
     * Refreshes the score TextView from the current score.
     */
    public void updateScoreText() {
        scoreText.setText("Score: " + currentScore);
    }

    /**
     * Picks a hole for the next mole, never the one the mole is already using.
     */
    private int nextMoleIndex() {
        if (moles.size() <= 1) {
            return 0;
        }
        int index;
        do {
            index = random.nextInt(moles.size());
        } while (index == currentMoleIndex);
        return index;
    }

    /**
     * Called when the player taps a hole. Only the hole that currently holds a visible
     * mole scores a point, so tapping an empty hole (or a mole twice) does nothing.
     */
    private void onMoleTapped(int index) {
        if (!isGameRunning || index != currentMoleIndex) {
            return;
        }
        if (!moles.get(index).isVisible()) {
            return;
        }

        currentScore++;
        updateScoreText();
        hideMole();
    }

    /**
     * Ends the game and asks the player for their name and avatar colour.
     */
    private void endGame() {
        if (!isGameRunning) {
            return;
        }
        isGameRunning = false;
        stopMoleLoop();
        hideMole();

        Intent intent = new Intent(context, PlayerActivity.class);
        intent.putExtra(PlayerActivity.EXTRA_FINAL_SCORE, currentScore);
        context.startActivity(intent);

        if (context instanceof Activity) {
            ((Activity) context).finish();
        }
    }
}
