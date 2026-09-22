package runova.com;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.gson.Gson;

import java.util.Date;

import runova.com.data.entity.User;
import runova.com.data.model.Level;
import runova.com.data.model.QuestionnaireResponse;

/**
 * V1 - Questionnaire Activity for onboarding flow
 * Collects fitness data and level selection
 * Builds complete User object for database insertion
 * 
 * @version 1.0
 */
public class QuestionnaireActivity_v1 extends AppCompatActivity {
    
    private EditText etHeight;
    private EditText etWeight;
    private Spinner spinnerRunningExp;
    private Spinner spinnerAvailability;
    private Spinner spinnerGoal;
    private CardView cardBeginner;
    private CardView cardIntermediate;
    private CardView cardPro;
    private Button btnFinish;
    
    private Level selectedLevel = null;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_questionnaire_v1);
        
        // Initialize views
        etHeight = findViewById(R.id.etHeight);
        etWeight = findViewById(R.id.etWeight);
        spinnerRunningExp = findViewById(R.id.spinnerRunningExp);
        spinnerAvailability = findViewById(R.id.spinnerAvailability);
        spinnerGoal = findViewById(R.id.spinnerGoal);
        cardBeginner = findViewById(R.id.cardBeginner);
        cardIntermediate = findViewById(R.id.cardIntermediate);
        cardPro = findViewById(R.id.cardPro);
        btnFinish = findViewById(R.id.btnFinish);
        
        // Setup spinners
        setupSpinners();
        
        // Setup level card selection
        setupLevelCards();
        
        // Setup finish button
        btnFinish.setOnClickListener(v -> {
            if (validateQuestionnaire()) {
                buildUserAndProceed();
            }
        });
    }
    
    /**
     * Setup all spinner adapters with options
     */
    private void setupSpinners() {
        // Running Experience options
        String[] runningExpOptions = {
            "Select experience",
            "Never run before",
            "Less than 6 months",
            "6 months to 1 year",
            "1 to 2 years",
            "2+ years"
        };
        ArrayAdapter<String> expAdapter = new ArrayAdapter<>(
            this, android.R.layout.simple_spinner_item, runningExpOptions
        );
        expAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRunningExp.setAdapter(expAdapter);
        
        // Weekly Availability options
        String[] availabilityOptions = {
            "Select availability",
            "1-2 hours",
            "3-5 hours",
            "6-10 hours",
            "10+ hours"
        };
        ArrayAdapter<String> availAdapter = new ArrayAdapter<>(
            this, android.R.layout.simple_spinner_item, availabilityOptions
        );
        availAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerAvailability.setAdapter(availAdapter);
        
        // Primary Goal options
        String[] goalOptions = {
            "Select goal",
            "General Fitness",
            "Weight Loss",
            "Build Endurance",
            "Improve Speed",
            "Marathon Training"
        };
        ArrayAdapter<String> goalAdapter = new ArrayAdapter<>(
            this, android.R.layout.simple_spinner_item, goalOptions
        );
        goalAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGoal.setAdapter(goalAdapter);
    }
    
    /**
     * Setup level card click listeners for single-select behavior
     */
    private void setupLevelCards() {
        cardBeginner.setOnClickListener(v -> selectLevel(Level.BEGINNER, cardBeginner));
        cardIntermediate.setOnClickListener(v -> selectLevel(Level.INTERMEDIATE, cardIntermediate));
        cardPro.setOnClickListener(v -> selectLevel(Level.PRO, cardPro));
    }
    
    /**
     * Handle level card selection with visual feedback
     */
    private void selectLevel(Level level, CardView selectedCard) {
        selectedLevel = level;
        
        // Reset all cards to default state
        cardBeginner.setBackgroundResource(R.drawable.bg_level_card_v1);
        cardIntermediate.setBackgroundResource(R.drawable.bg_level_card_v1);
        cardPro.setBackgroundResource(R.drawable.bg_level_card_v1);
        
        // Highlight selected card with border
        selectedCard.setBackgroundResource(R.drawable.bg_level_card_selected_v1);
    }
    
    /**
     * Validate all questionnaire fields
     */
    private boolean validateQuestionnaire() {
        String heightStr = etHeight.getText().toString().trim();
        String weightStr = etWeight.getText().toString().trim();
        
        // Height validation: 100-250 cm
        if (heightStr.isEmpty()) {
            etHeight.setError("Required");
            etHeight.requestFocus();
            return false;
        }
        
        int height = Integer.parseInt(heightStr);
        if (height < 100 || height > 250) {
            etHeight.setError("Height must be 100-250 cm");
            etHeight.requestFocus();
            return false;
        }
        
        // Weight validation: 30-200 kg
        if (weightStr.isEmpty()) {
            etWeight.setError("Required");
            etWeight.requestFocus();
            return false;
        }
        
        int weight = Integer.parseInt(weightStr);
        if (weight < 30 || weight > 200) {
            etWeight.setError("Weight must be 30-200 kg");
            etWeight.requestFocus();
            return false;
        }
        
        // Running Experience validation
        if (spinnerRunningExp.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select running experience", Toast.LENGTH_SHORT).show();
            return false;
        }
        
        // Availability validation
        if (spinnerAvailability.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select weekly availability", Toast.LENGTH_SHORT).show();
            return false;
        }
        
        // Goal validation
        if (spinnerGoal.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select primary goal", Toast.LENGTH_SHORT).show();
            return false;
        }
        
        // Level card validation
        if (selectedLevel == null) {
            Toast.makeText(this, "Please select your fitness level", Toast.LENGTH_SHORT).show();
            return false;
        }
        
        return true;
    }
    
    /**
     * Build complete User object and proceed to Loading Activity
     */
    private void buildUserAndProceed() {
        // Get personal info from Intent extras (from SignInActivity)
        String firstName = getIntent().getStringExtra("firstName");
        String lastName = getIntent().getStringExtra("lastName");
        long dobMillis = getIntent().getLongExtra("dateOfBirth", 0);
        Date dateOfBirth = new Date(dobMillis);
        String gender = getIntent().getStringExtra("gender");
        
        // Get questionnaire data
        int heightCm = Integer.parseInt(etHeight.getText().toString().trim());
        int weightKg = Integer.parseInt(etWeight.getText().toString().trim());
        String runningExp = spinnerRunningExp.getSelectedItem().toString();
        String weeklyAvail = spinnerAvailability.getSelectedItem().toString();
        String goal = spinnerGoal.getSelectedItem().toString();
        
        // Build QuestionnaireResponse and serialize to JSON
        QuestionnaireResponse response = new QuestionnaireResponse();
        response.setHeightCm(heightCm);
        response.setWeightKg(weightKg);
        response.setRunningExperience(runningExp);
        response.setWeeklyAvailability(weeklyAvail);
        response.setPrimaryGoal(goal);
        
        Gson gson = new Gson();
        String questionnaireJson = gson.toJson(response);
        
        // Build complete User entity with all fields
        User user = new User(
            selectedLevel,          // level
            firstName,              // firstName
            lastName,               // lastName
            dateOfBirth,            // dateOfBirth
            gender,                 // gender
            heightCm,               // heightCm
            weightKg,               // weightKg
            runningExp,             // runningExperience
            weeklyAvail,            // weeklyAvailability
            goal,                   // primaryGoal
            questionnaireJson,      // questionnaireJson
            new Date()              // createdAt
        );
        
        // Pass User object to LoadingActivity via Serializable
        Intent intent = new Intent(QuestionnaireActivity_v1.this, LoadingActivity_v1.class);
        intent.putExtra("user", user);
        startActivity(intent);
        finish(); // Prevent back navigation
    }
}
