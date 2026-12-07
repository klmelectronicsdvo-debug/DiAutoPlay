package app.diautoplay;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/** Home screen of the merged app: two tiles that open the DiAuto and DiPlay screens. */
public class HomeActivity extends Activity {

    private static final String[] NAMES = {"DiAuto", "DiPlay"};
    private static final String[] SUBTITLES = {"Android Auto", "Apple CarPlay"};
    private static final String[] TARGETS = {
            "com.andrerinas.openheadunit.main.MainActivity",
            "com.shilapi.xcertplay.DiPlayActivity"
    };
    private static final int[] COLORS = {0xFF1E88E5, 0xFF43A047};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        boolean landscape = getResources().getConfiguration().orientation
                == Configuration.ORIENTATION_LANDSCAPE;
        int pad = dp(12);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(landscape ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF121212);
        root.setPadding(pad, pad, pad, pad);

        for (int i = 0; i < 2; i++) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    landscape ? 0 : LinearLayout.LayoutParams.MATCH_PARENT,
                    landscape ? LinearLayout.LayoutParams.MATCH_PARENT : 0,
                    1f);
            lp.setMargins(pad / 2, pad / 2, pad / 2, pad / 2);
            root.addView(makeTile(i), lp);
        }
        setContentView(root);
    }

    private View makeTile(final int index) {
        LinearLayout tile = new LinearLayout(this);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.CENTER);
        tile.setClickable(true);
        tile.setFocusable(true);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(COLORS[index]);
        bg.setCornerRadius(dp(20));
        tile.setBackground(new RippleDrawable(ColorStateList.valueOf(0x44FFFFFF), bg, null));

        TextView title = new TextView(this);
        title.setText(NAMES[index]);
        title.setTextColor(Color.WHITE);
        title.setTextSize(32);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        tile.addView(title);

        TextView sub = new TextView(this);
        sub.setText(SUBTITLES[index]);
        sub.setTextColor(Color.WHITE);
        sub.setAlpha(0.85f);
        sub.setTextSize(15);
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, dp(6), 0, 0);
        tile.addView(sub);

        tile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                open(index);
            }
        });
        return tile;
    }

    private void open(int index) {
        try {
            Intent intent = new Intent(Intent.ACTION_MAIN);
            intent.setComponent(new ComponentName(getPackageName(), TARGETS[index]));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Could not open " + NAMES[index] + ": " + e.getClass().getSimpleName(),
                    Toast.LENGTH_LONG).show();
        }
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
