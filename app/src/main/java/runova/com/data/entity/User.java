package runova.com.data.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;
import java.util.Date;

import runova.com.data.model.Level;

/**
 * V1 - User profile entity (single row expected)
 * Stores user level and questionnaire responses as JSON
 * V2 - Added personal info and questionnaire fields for onboarding
 * 
 * Expandable: Add profile picture, bio, preferences later
 * @version 2.0
 */
@Entity(tableName = "users")
public class User implements Serializable {
    
    @PrimaryKey(autoGenerate = true)
    private long id;
    
    @NonNull
    @ColumnInfo(name = "level")
    private Level level;
    
    // V2 - Personal information fields
    @ColumnInfo(name = "first_name")
    private String firstName;
    
    @ColumnInfo(name = "last_name")
    private String lastName;
    
    @ColumnInfo(name = "date_of_birth")
    private Date dateOfBirth;
    
    @ColumnInfo(name = "gender")
    private String gender;
    
    // V2 - Questionnaire fields
    @ColumnInfo(name = "height_cm")
    private int heightCm;
    
    @ColumnInfo(name = "weight_kg")
    private int weightKg;
    
    @ColumnInfo(name = "running_experience")
    private String runningExperience;
    
    @ColumnInfo(name = "weekly_availability")
    private String weeklyAvailability;
    
    @ColumnInfo(name = "primary_goal")
    private String primaryGoal;
    
    @ColumnInfo(name = "questionnaire_json")
    private String questionnaireJson; // JSON serialized QuestionnaireResponse
    
    @ColumnInfo(name = "created_at")
    private Date createdAt;
    
    // V3 - Notes field for test data marking
    @ColumnInfo(name = "notes")
    private String notes;
    
    // V1 - Basic constructor (kept for backward compatibility)
    @androidx.room.Ignore
    public User(@NonNull Level level, String questionnaireJson, Date createdAt) {
        this.level = level;
        this.questionnaireJson = questionnaireJson;
        this.createdAt = createdAt;
    }
    
    // V2 - Full constructor with all onboarding fields
    public User(@NonNull Level level, String firstName, String lastName, Date dateOfBirth,
                String gender, int heightCm, int weightKg, String runningExperience,
                String weeklyAvailability, String primaryGoal, String questionnaireJson, Date createdAt) {
        this.level = level;
        this.firstName = firstName;
        this.lastName = lastName;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.heightCm = heightCm;
        this.weightKg = weightKg;
        this.runningExperience = runningExperience;
        this.weeklyAvailability = weeklyAvailability;
        this.primaryGoal = primaryGoal;
        this.questionnaireJson = questionnaireJson;
        this.createdAt = createdAt;
    }
    
    // Getters
    public long getId() {
        return id;
    }
    
    @NonNull
    public Level getLevel() {
        return level;
    }
    
    public String getFirstName() {
        return firstName;
    }
    
    public String getLastName() {
        return lastName;
    }
    
    public Date getDateOfBirth() {
        return dateOfBirth;
    }
    
    public String getGender() {
        return gender;
    }
    
    public int getHeightCm() {
        return heightCm;
    }
    
    public int getWeightKg() {
        return weightKg;
    }
    
    public String getRunningExperience() {
        return runningExperience;
    }
    
    public String getWeeklyAvailability() {
        return weeklyAvailability;
    }
    
    public String getPrimaryGoal() {
        return primaryGoal;
    }
    
    public String getQuestionnaireJson() {
        return questionnaireJson;
    }
    
    public Date getCreatedAt() {
        return createdAt;
    }
    
    // Setters
    public void setId(long id) {
        this.id = id;
    }
    
    public void setLevel(@NonNull Level level) {
        this.level = level;
    }
    
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
    
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
    
    public void setDateOfBirth(Date dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }
    
    public void setGender(String gender) {
        this.gender = gender;
    }
    
    public void setHeightCm(int heightCm) {
        this.heightCm = heightCm;
    }
    
    public void setWeightKg(int weightKg) {
        this.weightKg = weightKg;
    }
    
    public void setRunningExperience(String runningExperience) {
        this.runningExperience = runningExperience;
    }
    
    public void setWeeklyAvailability(String weeklyAvailability) {
        this.weeklyAvailability = weeklyAvailability;
    }
    
    public void setPrimaryGoal(String primaryGoal) {
        this.primaryGoal = primaryGoal;
    }
    
    public void setQuestionnaireJson(String questionnaireJson) {
        this.questionnaireJson = questionnaireJson;
    }
    
    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
}
