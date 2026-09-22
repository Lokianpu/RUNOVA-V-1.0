package runova.com;

import android.app.Activity;
import android.content.Intent;
import android.view.View;
import android.widget.ImageButton;

public class NavigationBar {

    public static void setup(final Activity activity) {
        // Home button
        ImageButton homeBtn = activity.findViewById(R.id.homeb);
        homeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (activity instanceof MainActivity) return;
                Intent intent = new Intent(activity, MainActivity.class);
                activity.startActivity(intent);
                activity.overridePendingTransition(0, 0);
            }
        });

        // Analytics button
        ImageButton analyticsBtn = activity.findViewById(R.id.analyticsb);
        analyticsBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (activity instanceof Analytics) return;
                Intent intent = new Intent(activity, Analytics.class);
                activity.startActivity(intent);
                activity.overridePendingTransition(0, 0);
            }
        });

        // Targets button - V3: opens today's board
        ImageButton targetBtn = activity.findViewById(R.id.targetb);
        targetBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (activity instanceof Targets) return;
                Intent intent = new Intent(activity, Targets.class);
                activity.startActivity(intent);
                activity.overridePendingTransition(0, 0);
            }
        });

        // Profile button
        ImageButton profileBtn = activity.findViewById(R.id.profileb);
        profileBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (activity instanceof Profile) return;
                Intent intent = new Intent(activity, Profile.class);
                activity.startActivity(intent);
                activity.overridePendingTransition(0, 0);
            }
        });

        // Settings button (top-right)
        ImageButton settingsBtn = activity.findViewById(R.id.settingsb);
        if (settingsBtn != null) {
            settingsBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (activity instanceof Settings) return;
                    Intent intent = new Intent(activity, Settings.class);
                    activity.startActivity(intent);
                    activity.overridePendingTransition(0, 0);
                }
            });
        }
    }
}
