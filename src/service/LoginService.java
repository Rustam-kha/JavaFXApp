package service;

import org.bson.Document;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import database.MongoDBConnection;

public class LoginService {

    public String loginUser(String email, String password) {
        try {
            System.out.println("=== Login Attempt ===");
            System.out.println("Email: " + email);
            System.out.println("Password: " + password);
            
            // Validation
            if (email == null || email.trim().isEmpty()) {
                System.out.println("Error: Email is empty");
                return "EMAIL_EMPTY";
            }
            if (password == null || password.trim().isEmpty()) {
                System.out.println("Error: Password is empty");
                return "PASSWORD_EMPTY";
            }
            
            MongoDatabase database = MongoDBConnection.connect();
            MongoCollection<Document> collection = database.getCollection("users");
            
            // First, let's see all users in database
            System.out.println("=== All users in database ===");
            for (Document doc : collection.find()) {
                System.out.println("User: " + doc.getString("email") + " | Role: " + doc.getString("role"));
            }
            
            // Try to find the user
            Document user = collection.find(
                new Document("email", email.trim().toLowerCase())
            ).first();
            
            if (user == null) {
                System.out.println("User not found with email: " + email.trim().toLowerCase());
                return "INVALID";
            }
            
            System.out.println("Found user: " + user.getString("email"));
            System.out.println("Stored password: " + user.getString("password"));
            System.out.println("Entered password: " + password);
            
            // Check password
            if (user.getString("password").equals(password)) {
                String role = user.getString("role");
                System.out.println("Login successful! Role: " + role);
                return role != null ? role : "user";
            } else {
                System.out.println("Password mismatch!");
                return "INVALID";
            }
            
        } catch (Exception e) {
            System.err.println("Login Error: " + e.getMessage());
            e.printStackTrace();
            return "ERROR";
        }
    }
}