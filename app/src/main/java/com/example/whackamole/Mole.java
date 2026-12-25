package com.example.whackamole;

import android.widget.ImageView;

/**
 * A single mole hole. The mole knows which hole it belongs to, which ImageView draws it
 * and whether it is currently visible (i.e. whether the mole has popped up).
 */
public class Mole {

    private final int index;
    private final ImageView imageView;
    private boolean isVisible;

    /**
     * @param index     position of the hole in the 3x3 grid (0 to 8)
     * @param imageView the ImageView that draws this hole
     */
    public Mole(int index, ImageView imageView) {
        this.index = index;
        this.imageView = imageView;
        this.isVisible = false;
        imageView.setImageResource(R.drawable.img_without_mole);
    }

    public int getIndex() {
        return index;
    }

    public ImageView getImageView() {
        return imageView;
    }

    public boolean isVisible() {
        return isVisible;
    }

    /**
     * Shows or hides the mole by swapping the hole image and remembers the new state.
     */
    public void setVisible(boolean visible) {
        this.isVisible = visible;
        imageView.setImageResource(visible ? R.drawable.img_with_mole : R.drawable.img_without_mole);
    }
}
