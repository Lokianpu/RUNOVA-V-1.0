package runova.com;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;
import java.util.Date;

import runova.com.adapter.GenderAdapter_v1;

/**
 * V1 - Sign In Activity for onboarding flow
 * Collects basic user information: name, DOB, gender
 * Validates inputs before proceeding to questionnaire
 * 
 * @version 1.0
 */
public class SignInActivity_v1 extends AppCompatActivity {
    
    private EditText etFirstName;
    private EditText etLastName;
    private EditText etDateOfBirth;
    private Spinner spinnerGender;
    private Button btnProceed;
    
    private Date selectedDateOfBirth;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_in_v1);
        
        // Initialize views
        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        etDateOfBirth = findViewById(R.id.etDateOfBirth);
        spinnerGender = findViewById(R.id.spinnerGender);
        btnProceed = findViewById(R.id.btnProceed);
        
        // Setup Gender Spinner
        setupGenderSpinner();
        
        // Setup Date Picker
        setupDatePicker();
        
        // Setup Proceed Button
        btnProceed.setOnClickListener(v -> {
            if (validateInputs()) {
                proceedToQuestionnaire();
            }
        });
    }
    
    /**
     * Setup gender spinner with custom adapter
     */
    private void setupGenderSpinner() {
        String[] genderOptions = {
            "Select Gender",
            "Male",
            "Female",
            "Prefer not to say"
        };
        
        GenderAdapter_v1 adapter = new GenderAdapter_v1(this, genderOptions);
        spinnerGender.setAdapter(adapter);
    }
    
    /**
     * Setup date picker dialog for DOB field
     */
    private void setupDatePicker() {
        etDateOfBirth.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR) - 20; // Default to 20 years ago
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);
            
            DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    // Create date object
                    Calendar selectedDate = Calendar.getInstance();
                    selectedDate.set(selectedYear, selectedMonth, selectedDay);
                    selectedDateOfBirth = selectedDate.getTime();
                    
                    // Format and display date
                    String dateString = selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear;
                    etDateOfBirth.setText(dateString);
                },
                year,
                month,
                day
            );
            
            // Set max date to today
            datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
            datePickerDialog.show();
        });
    }
    
    /**
     * Validate all input fields
     * 
     * @return true if all validations pass
     */
    private boolean validateInputs() {
        String firstName = etFirstName.getText().toString().trim();
        String lastName = etLastName.getText().toString().trim();
        
        // First Name validation: 2-50 chars, letters + spaces only
        if (firstName.length() < 2 || firstName.length() > 50) {
            etFirstName.setError("Name must be 2-50 characters");
            etFirstName.requestFocus();
            return false;
        }
        
        if (!firstName.matches("[a-zA-Z ]+")) {
            etFirstName.setError("Name must contain only letters and spaces");
            etFirstName.requestFocus();
            return false;
        }
        
        // Last Name validation: 2-50 chars, letters + spaces only
        if (lastName.length() < 2 || lastName.length() > 50) {
            etLastName.setError("Name must be 2-50 characters");
            etLastName.requestFocus();
            return false;
        }
        
        if (!lastName.matches("[a-zA-Z ]+")) {
            etLastName.setError("Name must contain only letters and spaces");
            etLastName.requestFocus();
            return false;
        }
        
        // DOB validation: must be selected
        if (selectedDateOfBirth == null) {
            Toast.makeText(this, "Please select your date of birth", Toast.LENGTH_SHORT).show();
            return false;
        }
        
        // Age validation: must be >= 13
        Calendar today = Calendar.getInstance();
        Calendar dob = Calendar.getInstance();
        dob.setTime(selectedDateOfBirth);
        
        int age = today.get(Calendar.YEAR) - dob.get(Calendar.YEAR);
        
        // Adjust age if birthday hasn't occurred yet this year
        if (today.get(Calendar.DAY_OF_YEAR) < dob.get(Calendar.DAY_OF_YEAR)) {
            age--;
        }
        
        if (age < 13) {
            Toast.makeText(this, "You must be at least 13 years old", Toast.LENGTH_SHORT).show();
            return false;
        }
        
        // Gender validation: must be selected (not placeholder)
        if (spinnerGender.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select your gender", Toast.LENGTH_SHORT).show();
            return false;
        }
        
        return true;
    }
    
    /**
     * Navigate to Questionnaire Activity with user data
     */
    private void proceedToQuestionnaire() {
        Intent intent = new Intent(SignInActivity_v1.this, QuestionnaireActivity_v1.class);
        
        // Pass data via Intent extras
        intent.putExtra("firstName", etFirstName.getText().toString().trim());
        intent.putExtra("lastName", etLastName.getText().toString().trim());
        intent.putExtra("dateOfBirth", selectedDateOfBirth.getTime());
        intent.putExtra("gender", spinnerGender.getSelectedItem().toString());
        
        startActivity(intent);
        finish(); // Prevent back navigation
    }
}
