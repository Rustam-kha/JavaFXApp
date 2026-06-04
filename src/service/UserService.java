package service;

import org.bson.Document;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import database.MongoDBConnection;
import model.User;
import java.util.ArrayList;
import java.util.List;

public class UserService {

    // CREATE - Register new user
    public String registerUser(User user) {
        try {
            // Validation checks
            if (user.getName() == null || user.getName().trim().isEmpty()) {
                return "NAME_EMPTY";
            }
            if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
                return "EMAIL_EMPTY";
            }
            if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
                return "PASSWORD_EMPTY";
            }
            if (user.getPassword().length() < 4) {
                return "PASSWORD_SHORT";
            }
            
            // Email format validation
            if (!user.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                return "INVALID_EMAIL";
            }
            
            MongoDatabase database = MongoDBConnection.connect();
            MongoCollection<Document> collection = database.getCollection("users");
            
            // Check if email already exists
            Document existingUser = collection.find(Filters.eq("email", user.getEmail().trim().toLowerCase())).first();
            if (existingUser != null) {
                return "EMAIL_EXISTS";
            }
            
            // Create user document
            Document document = new Document("name", user.getName().trim())
                    .append("email", user.getEmail().trim().toLowerCase())
                    .append("password", user.getPassword())
                    .append("role", user.getRole() != null ? user.getRole() : "user");
            
            collection.insertOne(document);
            return "SUCCESS";
        } catch (Exception e) {
            System.err.println("Registration Error: " + e.getMessage());
            return "ERROR";
        }
    }
    
    // READ - Get user by email
    public User getUserByEmail(String email) {
        try {
            if (email == null || email.trim().isEmpty()) {
                return null;
            }
            
            MongoDatabase database = MongoDBConnection.connect();
            MongoCollection<Document> collection = database.getCollection("users");
            
            Document doc = collection.find(Filters.eq("email", email.trim().toLowerCase())).first();
            if (doc != null) {
                return new User(
                    doc.getString("name"),
                    doc.getString("email"),
                    doc.getString("password"),
                    doc.getString("role")
                );
            }
            return null;
        } catch (Exception e) {
            System.err.println("Get User Error: " + e.getMessage());
            return null;
        }
    }
    
    // UPDATE - Update user profile
    public String updateUser(String email, String newName, String newPassword) {
        try {
            if (email == null || email.trim().isEmpty()) {
                return "EMAIL_EMPTY";
            }
            
            MongoDatabase database = MongoDBConnection.connect();
            MongoCollection<Document> collection = database.getCollection("users");
            
            Document updateDoc = new Document();
            if (newName != null && !newName.trim().isEmpty()) {
                updateDoc.append("name", newName.trim());
            }
            if (newPassword != null && !newPassword.trim().isEmpty()) {
                if (newPassword.length() < 4) {
                    return "PASSWORD_SHORT";
                }
                updateDoc.append("password", newPassword);
            }
            
            if (updateDoc.isEmpty()) {
                return "NO_CHANGES";
            }
            
            collection.updateOne(
                Filters.eq("email", email.trim().toLowerCase()), 
                new Document("$set", updateDoc)
            );
            return "SUCCESS";
        } catch (Exception e) {
            System.err.println("Update User Error: " + e.getMessage());
            return "ERROR";
        }
    }
    
    // DELETE - Delete user account
    public String deleteUser(String email) {
        try {
            if (email == null || email.trim().isEmpty()) {
                return "EMAIL_EMPTY";
            }
            
            MongoDatabase database = MongoDBConnection.connect();
            MongoCollection<Document> collection = database.getCollection("users");
            MongoCollection<Document> bookingCollection = database.getCollection("bookings");
            
            // Delete user's bookings first
            bookingCollection.deleteMany(Filters.eq("userEmail", email.trim().toLowerCase()));
            
            // Delete user
            long deletedCount = collection.deleteOne(Filters.eq("email", email.trim().toLowerCase())).getDeletedCount();
            
            if (deletedCount > 0) {
                return "SUCCESS";
            } else {
                return "USER_NOT_FOUND";
            }
        } catch (Exception e) {
            System.err.println("Delete User Error: " + e.getMessage());
            return "ERROR";
        }
    }
    
    // READ ALL - Get all users
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        try {
            MongoDatabase database = MongoDBConnection.connect();
            MongoCollection<Document> collection = database.getCollection("users");
            
            for (Document doc : collection.find()) {
                // Skip admin users if needed, or include all
                users.add(new User(
                    doc.getString("name"),
                    doc.getString("email"),
                    doc.getString("password"),
                    doc.getString("role")
                ));
            }
        } catch (Exception e) {
            System.err.println("Get All Users Error: " + e.getMessage());
        }
        return users;
    }
    
    // Search users by name or email
    public List<User> searchUsers(String searchTerm) {
        List<User> users = new ArrayList<>();
        try {
            MongoDatabase database = MongoDBConnection.connect();
            MongoCollection<Document> collection = database.getCollection("users");
            
            Document regexQuery = new Document("$regex", searchTerm).append("$options", "i");
            Document searchCondition = new Document("$or", List.of(
                new Document("name", regexQuery),
                new Document("email", regexQuery)
            ));
            
            for (Document doc : collection.find(searchCondition)) {
                users.add(new User(
                    doc.getString("name"),
                    doc.getString("email"),
                    doc.getString("password"),
                    doc.getString("role")
                ));
            }
        } catch (Exception e) {
            System.err.println("Search Users Error: " + e.getMessage());
        }
        return users;
    }
    
    // Change user role (admin only)
    public String changeUserRole(String email, String newRole) {
        try {
            if (!newRole.equals("user") && !newRole.equals("admin")) {
                return "INVALID_ROLE";
            }
            
            MongoDatabase database = MongoDBConnection.connect();
            MongoCollection<Document> collection = database.getCollection("users");
            
            collection.updateOne(
                Filters.eq("email", email.trim().toLowerCase()),
                new Document("$set", new Document("role", newRole))
            );
            return "SUCCESS";
        } catch (Exception e) {
            System.err.println("Change Role Error: " + e.getMessage());
            return "ERROR";
        }
    }
}