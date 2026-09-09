package runova.com;

import android.os.Bundle;
import android.content.Intent;
import android.view.View;
import android.widget.ImageButton;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Targets extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_targets);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main3), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setupNavigation();
    }
    
    private void setupNavigation() {
        // Home button
        ImageButton homeBtn = findViewById(R.id.homeb);
        homeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Targets.this, MainActivity.class);
                startActivity(intent);
                overridePendingTransition(0, 0);
            }
        });
        
        // Analytics button
        ImageButton analyticsBtn = findViewById(R.id.analyticsb);
        analyticsBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Targets.this, Analytics.class);
                startActivity(intent);
                overridePendingTransition(0, 0);
            }
        });
        
        // Profile button
        ImageButton profileBtn = findViewById(R.id.profileb);
        profileBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Targets.this, Profile.class);
                startActivity(intent);
                overridePendingTransition(0, 0);
            }
        });
        
        // Settings button (top-right)
        ImageButton settingsBtn = findViewById(R.id.settingsb);
        settingsBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Targets.this, Settings.class);
                startActivity(intent);
                overridePendingTransition(0, 0);
            }
        });
    }
}
