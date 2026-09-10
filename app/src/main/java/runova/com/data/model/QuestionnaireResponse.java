package runova.com.data.model;

/**
 * V1 - Basic questionnaire data structure
 * Holds user responses from onboarding questionnaire
 * Serialized to JSON and stored in User entity
 * 
 * Expandable: Add validation logic, scoring methods, more fields later
 * @version 1.0
 */
public class QuestionnaireResponse {
    
    private int fitnessLevel;          // 1-10 scale: self-assessed fitness
    private int experienceYears;       // Years of training/running experience
    private String primaryGoal;        // e.g., "Weight loss", "Endurance", "Strength"
    private int availableHoursPerWeek; // Weekly training availability (hours)
    private boolean hasInjuries;       // Current injury status
    
    // V1 - Basic constructor
    public QuestionnaireResponse() {
    }
    
    public QuestionnaireResponse(int fitnessLevel, int experienceYears, String primaryGoal, 
                                 int availableHoursPerWeek, boolean hasInjuries) {
        this.fitnessLevel = fitnessLevel;
        this.experienceYears = experienceYears;
        this.primaryGoal = primaryGoal;
        this.availableHoursPerWeek = availableHoursPerWeek;
        this.hasInjuries = hasInjuries;
    }
    
    // Getters
    public int getFitnessLevel() {
        return fitnessLevel;
    }
    
    public int getExperienceYears() {
        return experienceYears;
    }
    
    public String getPrimaryGoal() {
        return primaryGoal;
    }
    
    public int getAvailableHoursPerWeek() {
        return availableHoursPerWeek;
    }
    
    public boolean isHasInjuries() {
        return hasInjuries;
    }
    
    // Setters
    public void setFitnessLevel(int fitnessLevel) {
        this.fitnessLevel = fitnessLevel;
    }
    
    public void setExperienceYears(int experienceYears) {
        this.experienceYears = experienceYears;
    }
    
    public void setPrimaryGoal(String primaryGoal) {
        this.primaryGoal = primaryGoal;
    }
    
    public void setAvailableHoursPerWeek(int availableHoursPerWeek) {
        this.availableHoursPerWeek = availableHoursPerWeek;
    }
    
    public void setHasInjuries(boolean hasInjuries) {
        this.hasInjuries = hasInjuries;
    }
}
