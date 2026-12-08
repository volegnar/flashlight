package com.volegnar.flashlight;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.view.View;
import android.graphics.Color;
import android.view.Gravity;

public class MainActivity extends Activity {

    private Button button;

    private final BroadcastReceiver stateReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            boolean on = intent.getBooleanExtra(FlashlightService.EXTRA_ON, false);
            setButtonText(on);
        }
    };

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setBackgroundColor(Color.BLACK);

        button = new Button(this);
        button.setTextSize(24);

        layout.addView(button,
                       new LinearLayout.LayoutParams(
                           LinearLayout.LayoutParams.MATCH_PARENT,
                           120
                       )
                       );

        setContentView(layout);

        button.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(MainActivity.this, FlashlightService.class);
                    intent.setAction(FlashlightService.ACTION_TOGGLE);
                    startService(intent);
                }
            });
    }

    private void setButtonText(boolean on) {
        if (button != null) {
            button.setText(on ? "TURN OFF" : "TURN ON");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        setButtonText(FlashlightService.isFlashlightOn());
        IntentFilter filter = new IntentFilter(FlashlightService.ACTION_STATE_CHANGED);
        registerReceiver(stateReceiver, filter);
    }

    @Override
    protected void onPause() {
        // Deliberately NOT turning the light off here anymore.
        // The service keeps it on through rotation, screen-off, etc.
        try {
            unregisterReceiver(stateReceiver);
        } catch (Exception e) {
        }
        super.onPause();
    }
}
