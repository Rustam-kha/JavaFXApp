package service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.MongoDatabase;
import database.MongoDBConnection;
import model.Booking;
import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Updates.set;

public class BookingService {

    // CREATE - Book a slot
    public synchronized boolean bookSlot(Booking booking) {
        try {
            // Validation
            if (booking.getUserEmail() == null || booking.getUserEmail().isEmpty()) {
                return false;
            }
            if (booking.getSlotNumber() == null || booking.getSlotNumber().isEmpty()) {
                return false;
            }
            
            MongoDatabase database = MongoDBConnection.connect();
            MongoCollection<Document> slotCollection = database.getCollection("slots");
            MongoCollection<Document> bookingCollection = database.getCollection("bookings");
            
            // Check if slot exists
            Document slot = slotCollection.find(eq("slotNumber", booking.getSlotNumber().toUpperCase())).first();
            if (slot == null) {
                return false;
            }
            
            // Check if slot is available
            String status = slot.getString("status");
            if (!status.equals("Available")) {
                return false;
            }
            
            // Check if user already has an active booking for this slot
            Document existingBooking = bookingCollection.find(
                eq("slotNumber", booking.getSlotNumber().toUpperCase())
            ).first();
            
            if (existingBooking != null && "Booked".equals(existingBooking.getString("status"))) {
                return false;
            }
            
            // Create booking
            Document bookingDocument = new Document("userEmail", booking.getUserEmail().toLowerCase())
                    .append("slotNumber", booking.getSlotNumber().toUpperCase())
                    .append("entryTime", booking.getEntryTime())
                    .append("exitTime", "")
                    .append("fee", 0)
                    .append("status", "Booked");
            
            bookingCollection.insertOne(bookingDocument);
            
            // Update slot status
            slotCollection.updateOne(
                eq("slotNumber", booking.getSlotNumber().toUpperCase()),
                set("status", "Occupied")
            );
            
            return true;
        } catch (Exception e) {
            System.err.println("Book Slot Error: " + e.getMessage());
            return false;
        }
    }
    
    // UPDATE - Exit from slot
    public boolean exitSlot(String slotNumber) {
        try {
            if (slotNumber == null || slotNumber.isEmpty()) {
                return false;
            }
            
            MongoDatabase database = MongoDBConnection.connect();
            MongoCollection<Document> slotCollection = database.getCollection("slots");
            MongoCollection<Document> bookingCollection = database.getCollection("bookings");
            
            // Find active booking for this slot
            Document booking = bookingCollection.find(
                eq("slotNumber", slotNumber.toUpperCase())
            ).first();
            
            if (booking == null) {
                return false;
            }
            
            String status = booking.getString("status");
            if (!"Booked".equals(status)) {
                return false;
            }
            
            String entryTime = booking.getString("entryTime");
            LocalDateTime entry = LocalDateTime.parse(entryTime);
            LocalDateTime exit = LocalDateTime.now();
            
            long hours = Duration.between(entry, exit).toHours();
            if (hours == 0) {
                hours = 1;
            }
            
            // Fee calculation: 50 per hour
            double fee = hours * 50;
            
            // Update booking
            bookingCollection.updateOne(
                eq("slotNumber", slotNumber.toUpperCase()),
                new Document("$set", new Document("exitTime", exit.toString())
                    .append("fee", fee)
                    .append("status", "Completed"))
            );
            
            // Update slot status
            slotCollection.updateOne(
                eq("slotNumber", slotNumber.toUpperCase()),
                set("status", "Available")
            );
            
            return true;
        } catch (Exception e) {
            System.err.println("Exit Slot Error: " + e.getMessage());
            return false;
        }
    }
    
    // READ - Get all booking history
    public List<String> getBookingHistory() {
        List<String> history = new ArrayList<>();
        try {
            MongoDatabase database = MongoDBConnection.connect();
            MongoCollection<Document> collection = database.getCollection("bookings");
            
            MongoCursor<Document> cursor = collection.find().iterator();
            while (cursor.hasNext()) {
                Document doc = cursor.next();
                String data = "👤 User: " + doc.getString("userEmail") 
                            + " | 🅿️ Slot: " + doc.getString("slotNumber")
                            + " | 📊 Status: " + doc.getString("status")
                            + " | 💰 Fee: Rs. " + doc.get("fee");
                history.add(data);
            }
        } catch (Exception e) {
            System.err.println("Get History Error: " + e.getMessage());
        }
        return history;
    }
    
    // READ - Get user's booking history
    public List<String> getUserBookingHistory(String userEmail) {
        List<String> history = new ArrayList<>();
        try {
            MongoDatabase database = MongoDBConnection.connect();
            MongoCollection<Document> collection = database.getCollection("bookings");
            
            MongoCursor<Document> cursor = collection.find(eq("userEmail", userEmail.toLowerCase())).iterator();
            while (cursor.hasNext()) {
                Document doc = cursor.next();
                String data = "🅿️ Slot: " + doc.getString("slotNumber") 
                            + " | 📊 Status: " + doc.getString("status")
                            + " | 💰 Fee: Rs. " + doc.get("fee");
                history.add(data);
            }
        } catch (Exception e) {
            System.err.println("Get User History Error: " + e.getMessage());
        }
        return history;
    }
    
    // READ - Get active bookings
    public List<String> getActiveBookings() {
        List<String> activeBookings = new ArrayList<>();
        try {
            MongoDatabase database = MongoDBConnection.connect();
            MongoCollection<Document> collection = database.getCollection("bookings");
            
            MongoCursor<Document> cursor = collection.find(eq("status", "Booked")).iterator();
            while (cursor.hasNext()) {
                Document doc = cursor.next();
                String data = "👤 User: " + doc.getString("userEmail") 
                            + " | 🅿️ Slot: " + doc.getString("slotNumber");
                activeBookings.add(data);
            }
        } catch (Exception e) {
            System.err.println("Get Active Bookings Error: " + e.getMessage());
        }
        return activeBookings;
    }
    
    // Check if slot is available
    public boolean isSlotAvailable(String slotNumber) {
        try {
            MongoDatabase database = MongoDBConnection.connect();
            MongoCollection<Document> slotCollection = database.getCollection("slots");
            
            Document slot = slotCollection.find(eq("slotNumber", slotNumber.toUpperCase())).first();
            if (slot != null) {
                return "Available".equals(slot.getString("status"));
            }
            return false;
        } catch (Exception e) {
            System.err.println("Check Slot Error: " + e.getMessage());
            return false;
        }
    }
    
    // Cancel booking
    public boolean cancelBooking(String slotNumber) {
        try {
            MongoDatabase database = MongoDBConnection.connect();
            MongoCollection<Document> bookingCollection = database.getCollection("bookings");
            MongoCollection<Document> slotCollection = database.getCollection("slots");
            
            Document booking = bookingCollection.find(eq("slotNumber", slotNumber.toUpperCase())).first();
            if (booking == null || !"Booked".equals(booking.getString("status"))) {
                return false;
            }
            
            bookingCollection.deleteOne(eq("slotNumber", slotNumber.toUpperCase()));
            slotCollection.updateOne(eq("slotNumber", slotNumber.toUpperCase()), set("status", "Available"));
            
            return true;
        } catch (Exception e) {
            System.err.println("Cancel Booking Error: " + e.getMessage());
            return false;
        }
    }
}