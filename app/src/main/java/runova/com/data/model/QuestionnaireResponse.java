package runova.com.data.model;

/**
 * V1 - Basic questionnaire data structure
 * Holds user responses from onboarding questionnaire
 * Serialized to JSON and stored in User entity
 * V2 - Updated fields per onboarding brief specification
 * 
 * Expandable: Add validation logic, scoring methods, more fields later
 * @version 2.0
 */
public class QuestionnaireResponse {
    
    // V1 fields - kept for backward compatibility (deprecated)
    @Deprecated
    private int fitnessLevel;          // 1-10 scale: self-assessed fitness
    @Deprecated
    private int experienceYears;       // Years of training/running experience
    @Deprecated
    private int availableHoursPerWeek; // Weekly training availability (hours)
    @Deprecated
    private boolean hasInjuries;       // Current injury status
    
    // V2 - New onboarding fields per brief
    private int heightCm;              // Height in centimeters (100-250)
    private int weightKg;              // Weight in kilograms (30-200)
    private String runningExperience;  // Never run before / <6mo / 6mo-1yr / 1-2yr / 2+yr
    private String weeklyAvailability; // 1-2hr / 3-5hr / 6-10hr / 10+hr
    private String primaryGoal;        // General Fitness / Weight Loss / Build Endurance / Improve Speed / Marathon Training
    private String additionalNotes;    // Future use, optional
    
    // V2 - Default constructor
    public QuestionnaireResponse() {
    }
    
    // V1 - Old constructor (kept for backward compatibility)
    @Deprecated
    public QuestionnaireResponse(int fitnessLevel, int experienceYears, String primaryGoal, 
                                 int availableHoursPerWeek, boolean hasInjuries) {
        this.fitnessLevel = fitnessLevel;
        this.experienceYears = experienceYears;
        this.primaryGoal = primaryGoal;
        this.availableHoursPerWeek = availableHoursPerWeek;
        this.hasInjuries = hasInjuries;
    }
    
    // V2 - New constructor
    public QuestionnaireResponse(int heightCm, int weightKg, String runningExperience,
                                 String weeklyAvailability, String primaryGoal, String additionalNotes) {
        this.heightCm = heightCm;
        this.weightKg = weightKg;
        this.runningExperience = runningExperience;
        this.weeklyAvailability = weeklyAvailability;
        this.primaryGoal = primaryGoal;
        this.additionalNotes = additionalNotes;
    }
    
    // Getters - V1 (deprecated)
    @Deprecated
    public int getFitnessLevel() {
        return fitnessLevel;
    }
    
    @Deprecated
    public int getExperienceYears() {
        return experienceYears;
    }
    
    @Deprecated
    public int getAvailableHoursPerWeek() {
        return availableHoursPerWeek;
    }
    
    @Deprecated
    public boolean isHasInjuries() {
        return hasInjuries;
    }
    
    // Getters - V2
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
    
    public String getAdditionalNotes() {
        return additionalNotes;
    }
    
    // Setters - V1 (deprecated)
    @Deprecated
    public void setFitnessLevel(int fitnessLevel) {
        this.fitnessLevel = fitnessLevel;
    }
    
    @Deprecated
    public void setExperienceYears(int experienceYears) {
        this.experienceYears = experienceYears;
    }
    
    @Deprecated
    public void setAvailableHoursPerWeek(int availableHoursPerWeek) {
        this.availableHoursPerWeek = availableHoursPerWeek;
    }
    
    @Deprecated
    public void setHasInjuries(boolean hasInjuries) {
        this.hasInjuries = hasInjuries;
    }
    
    // Setters - V2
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
    
    public void setAdditionalNotes(String additionalNotes) {
        this.additionalNotes = additionalNotes;
    }
}
