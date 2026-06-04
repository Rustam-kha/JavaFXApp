package database;

import org.bson.Document;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;

public class DatabaseInitializer {
    
    private static boolean initialized = false;
    
    public static void initialize() {
        // Only initialize once
        if (initialized) {
            System.out.println("Database already initialized, skipping...");
            return;
        }
        
        try {
            System.out.println("Initializing database for the first time...");
            
            MongoDatabase database = MongoDBConnection.connect();
            
            // Get collections
            MongoCollection<Document> usersCollection = database.getCollection("users");
            MongoCollection<Document> slotsCollection = database.getCollection("slots");
          
            
            // Check if admin user exists - ONLY CREATE IF NOT EXISTS
            Document adminUser = usersCollection.find(Filters.eq("email", "admin@parking.com")).first();
            
            if (adminUser == null) {
                System.out.println("Creating admin user (first time setup)...");
                
                Document admin = new Document()
                    .append("name", "System Administrator")
                    .append("email", "admin@parking.com")
                    .append("password", "admin123")
                    .append("role", "admin");
                
                usersCollection.insertOne(admin);
                System.out.println("Admin user created successfully!");
                System.out.println("Email: admin@parking.com");
                System.out.println("Password: admin123");
            } else {
                System.out.println("Admin user already exists, skipping creation...");
            }
            
            // Check if slots exist - ONLY CREATE IF EMPTY
            if (slotsCollection.countDocuments() == 0) {
                System.out.println("Creating sample slots (first time setup)...");
                
                String[] slotNumbers = {"A1", "A2", "A3", "B1", "B2", "B3", "C1", "C2", "C3"};
                for (String slotNum : slotNumbers) {
                    Document slot = new Document()
                        .append("slotNumber", slotNum)
                        .append("status", "Available");
                    slotsCollection.insertOne(slot);
                }
                System.out.println("Created " + slotNumbers.length + " sample slots");
            } else {
                System.out.println("Slots already exist, skipping creation...");
            }
            
            initialized = true;
            System.out.println("Database initialization completed!");
            
        } catch (Exception e) {
            System.err.println("Database initialization error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public static boolean isInitialized() {
        return initialized;
    }
}