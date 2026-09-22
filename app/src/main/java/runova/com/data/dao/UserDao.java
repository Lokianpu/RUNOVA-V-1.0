package runova.com.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import runova.com.data.entity.User;
import runova.com.data.model.Level;

/**
 * V1 - User data access object
 * Provides basic CRUD operations for User entity
 * 
 * Expandable: Add update profile, multi-user support, authentication later
 * @version 1.0
 */
@Dao
public interface UserDao {
    
    // V1 - Insert new user
    @Insert
    long insert(User user);
    
    // V1 - Update existing user
    @Update
    void update(User user);
    
    // V1 - Delete user
    @Delete
    void delete(User user);
    
    // V1 - Get single user (assumes single user per app)
    @Query("SELECT * FROM users LIMIT 1")
    User getUser();
    
    // V1 - Get user level only
    @Query("SELECT level FROM users LIMIT 1")
    Level getUserLevel();
    
    // V1 - Delete all users (for testing/reset)
    @Query("DELETE FROM users")
    void deleteAll();
    
    // V3 - Get users by notes marker (for test data identification)
    @Query("SELECT * FROM users WHERE notes = :marker")
    List<User> getUsersByNotesMarker(String marker);
    
    // V3 - Delete users by notes marker (for test data cleanup)
    @Query("DELETE FROM users WHERE notes = :marker")
    int deleteByNotesMarker(String marker);
}
