package xyz.mr_mati.MegaCity.game.ui;

import android.app.Activity;
import android.view.View;

import androidx.constraintlayout.widget.ConstraintLayout;

import xyz.mr_mati.MegaCity.R;

public class LoadingScreen {

    private Activity activity;
    private ConstraintLayout mainLayout;

    public LoadingScreen(Activity activity)
    {
        this.activity = activity;

        mainLayout = (ConstraintLayout) activity.getLayoutInflater().inflate(R.layout.loadingscreen, null);
        activity.addContentView(mainLayout, new ConstraintLayout.LayoutParams(-1, -1));
    }

    public void hide()
    {
        if (mainLayout != null) {
            mainLayout.setVisibility(View.GONE);
        }
    }
}

