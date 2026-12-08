package com.volegnar.flashlight;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

public class FlashlightWidgetProvider extends AppWidgetProvider {

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        updateAll(context, appWidgetManager, appWidgetIds);
    }

    static void updateAll(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int i = 0; i < appWidgetIds.length; i++) {
            RemoteViews views = new RemoteViews(context.getPackageName(),
                                                R.layout.flashlight_widget);

            if (FlashlightService.isFlashlightOn()) {
                views.setImageViewResource(R.id.widget_icon, R.drawable.turnoff);
            } else {
                views.setImageViewResource(R.id.widget_icon, R.drawable.turnon);
            }

            Intent intent = new Intent(context, FlashlightService.class);
            intent.setAction(FlashlightService.ACTION_TOGGLE);
            PendingIntent pendingIntent = PendingIntent.getService(context, 0, intent,
                                                                   PendingIntent.FLAG_UPDATE_CURRENT);

            views.setOnClickPendingIntent(R.id.widget_icon, pendingIntent);
            appWidgetManager.updateAppWidget(appWidgetIds[i], views);
        }
    }

    @Override
    public void onDisabled(Context context) {
        // All widgets removed from the launcher: switch the light off.
        Intent intent = new Intent(context, FlashlightService.class);
        intent.setAction(FlashlightService.ACTION_OFF);
        context.startService(intent);
    }
}

