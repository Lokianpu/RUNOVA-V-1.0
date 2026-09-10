package runova.com.data.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.util.Date;

import runova.com.data.model.Level;

/**
 * V1 - User profile entity (single row expected)
 * Stores user level and questionnaire responses as JSON
 * 
 * Expandable: Add profile picture, bio, preferences later
 * @version 1.0
 */
@Entity(tableName = "users")
public class User {
    
    @PrimaryKey(autoGenerate = true)
    private long id;
    
    @NonNull
    @ColumnInfo(name = "level")
    private Level level;
    
    @ColumnInfo(name = "questionnaire_json")
    private String questionnaireJson; // JSON serialized QuestionnaireResponse
    
    @ColumnInfo(name = "created_at")
    private Date createdAt;
    
    // V1 - Basic constructor
    public User(@NonNull Level level, String questionnaireJson, Date createdAt) {
        this.level = level;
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
    
    public void setQuestionnaireJson(String questionnaireJson) {
        this.questionnaireJson = questionnaireJson;
    }
    
    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
}
