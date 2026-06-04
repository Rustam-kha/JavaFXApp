package service;

import java.util.ArrayList;
import java.util.List;
import org.bson.Document;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import database.MongoDBConnection;
import model.User;

public class AdminService {

    // Get all users with details
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        try {
            MongoDatabase database = MongoDBConnection.connect();
            MongoCollection<Document> collection = database.getCollection("users");
            
            for (Document doc : collection.find()) {
                User user = new User(
                    doc.getString("name"),
                    doc.getString("email"),
                    doc.getString("password"),
                    doc.getString("role")
                );
                users.add(user);
            }
        } catch (Exception e) {
            System.err.println("Get All Users Error: " + e.getMessage());
        }
        return users;
    }
    
    // Delete any user by email
    public String deleteUser(String email) {
        try {
            if (email == null || email.trim().isEmpty()) {
                return "EMAIL_EMPTY";
            }
            
            MongoDatabase database = MongoDBConnection.connect();
            MongoCollection<Document> collection = database.getCollection("users");
            MongoCollection<Document> bookingCollection = database.getCollection("bookings");
            
            // Check if user exists
            Document user = collection.find(Filters.eq("email", email.trim().toLowerCase())).first();
            if (user == null) {
                return "USER_NOT_FOUND";
            }
            
            // Don't allow deleting admin if it's the last admin
            if ("admin".equals(user.getString("role"))) {
                long adminCount = collection.countDocuments(Filters.eq("role", "admin"));
                if (adminCount <= 1) {
                    return "LAST_ADMIN";
                }
            }
            
            // Delete user's bookings
            bookingCollection.deleteMany(Filters.eq("userEmail", email.trim().toLowerCase()));
            
            // Delete user
            collection.deleteOne(Filters.eq("email", email.trim().toLowerCase()));
            return "SUCCESS";
        } catch (Exception e) {
            System.err.println("Delete User Error: " + e.getMessage());
            return "ERROR";
        }
    }
    
    // Get all bookings with details
    public List<Document> getAllBookings() {
        List<Document> bookings = new ArrayList<>();
        try {
            MongoDatabase database = MongoDBConnection.connect();
            MongoCollection<Document> collection = database.getCollection("bookings");
            
            for (Document doc : collection.find()) {
                bookings.add(doc);
            }
        } catch (Exception e) {
            System.err.println("Get All Bookings Error: " + e.getMessage());
        }
        return bookings;
    }
    
    // Get user statistics
    public Document getUserStatistics() {
        try {
            MongoDatabase database = MongoDBConnection.connect();
            MongoCollection<Document> userCollection = database.getCollection("users");
            MongoCollection<Document> bookingCollection = database.getCollection("bookings");
            MongoCollection<Document> slotCollection = database.getCollection("slots");
            
            long totalUsers = userCollection.countDocuments();
            long totalAdmins = userCollection.countDocuments(Filters.eq("role", "admin"));
            long totalBookings = bookingCollection.countDocuments();
            long activeBookings = bookingCollection.countDocuments(Filters.eq("status", "Booked"));
            long totalSlots = slotCollection.countDocuments();
            long availableSlots = slotCollection.countDocuments(Filters.eq("status", "Available"));
            
            Document stats = new Document();
            stats.append("totalUsers", totalUsers);
            stats.append("totalAdmins", totalAdmins);
            stats.append("totalBookings", totalBookings);
            stats.append("activeBookings", activeBookings);
            stats.append("totalSlots", totalSlots);
            stats.append("availableSlots", availableSlots);
            
            return stats;
        } catch (Exception e) {
            System.err.println("Get Statistics Error: " + e.getMessage());
            return new Document();
        }
    }
    
    // Get user's booking history
    public List<Document> getUserBookings(String userEmail) {
        List<Document> bookings = new ArrayList<>();
        try {
            MongoDatabase database = MongoDBConnection.connect();
            MongoCollection<Document> collection = database.getCollection("bookings");
            
            for (Document doc : collection.find(Filters.eq("userEmail", userEmail.trim().toLowerCase()))) {
                bookings.add(doc);
            }
        } catch (Exception e) {
            System.err.println("Get User Bookings Error: " + e.getMessage());
        }
        return bookings;
    }
    
    // Get total revenue
    public double getTotalRevenue() {
        try {
            MongoDatabase database = MongoDBConnection.connect();
            MongoCollection<Document> collection = database.getCollection("bookings");
            
            double totalRevenue = 0;
            for (Document doc : collection.find()) {
                Object feeObj = doc.get("fee");
                if (feeObj instanceof Number) {
                    totalRevenue += ((Number) feeObj).doubleValue();
                }
            }
            return totalRevenue;
        } catch (Exception e) {
            System.err.println("Get Revenue Error: " + e.getMessage());
            return 0;
        }
    }
}