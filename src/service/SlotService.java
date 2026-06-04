package service;

import java.util.ArrayList;
import java.util.List;
import org.bson.Document;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import database.MongoDBConnection;
import model.Slot;

public class SlotService {

    // CREATE - Add a new slot
    public String addSlot(Slot slot) {
        try {
            // Validation
            if (slot.getSlotNumber() == null || slot.getSlotNumber().trim().isEmpty()) {
                return "SLOT_NUMBER_EMPTY";
            }
            
            String slotNumber = slot.getSlotNumber().toUpperCase().trim();
            
            MongoDatabase database = MongoDBConnection.connect();
            MongoCollection<Document> collection = database.getCollection("slots");
            
            // Check if slot already exists
            Document existingSlot = collection.find(Filters.eq("slotNumber", slotNumber)).first();
            if (existingSlot != null) {
                return "SLOT_EXISTS";
            }
            
            Document document = new Document("slotNumber", slotNumber)
                    .append("status", slot.getStatus() != null ? slot.getStatus() : "Available");
            
            collection.insertOne(document);
            return "SUCCESS";
        } catch (Exception e) {
            System.err.println("Add Slot Error: " + e.getMessage());
            return "ERROR";
        }
    }
    
    // READ - Get all slots
    public List<String> getAllSlots() {
        List<String> slotList = new ArrayList<>();
        try {
            MongoDatabase database = MongoDBConnection.connect();
            MongoCollection<Document> collection = database.getCollection("slots");
            
            MongoCursor<Document> cursor = collection.find().iterator();
            while (cursor.hasNext()) {
                Document document = cursor.next();
                String slot = document.getString("slotNumber") + " - " + document.getString("status");
                slotList.add(slot);
            }
        } catch (Exception e) {
            System.err.println("Get All Slots Error: " + e.getMessage());
        }
        return slotList;
    }
    
    // READ - Get available slots
    public List<String> getAvailableSlots() {
        List<String> availableSlots = new ArrayList<>();
        try {
            MongoDatabase database = MongoDBConnection.connect();
            MongoCollection<Document> collection = database.getCollection("slots");
            
            MongoCursor<Document> cursor = collection.find(Filters.eq("status", "Available")).iterator();
            while (cursor.hasNext()) {
                Document document = cursor.next();
                availableSlots.add(document.getString("slotNumber"));
            }
        } catch (Exception e) {
            System.err.println("Get Available Slots Error: " + e.getMessage());
        }
        return availableSlots;
    }
    
    // READ - Search slot
    public boolean searchSlot(String slotNumber) {
        try {
            if (slotNumber == null || slotNumber.isEmpty()) {
                return false;
            }
            
            MongoDatabase database = MongoDBConnection.connect();
            MongoCollection<Document> collection = database.getCollection("slots");
            
            Document slot = collection.find(Filters.eq("slotNumber", slotNumber.toUpperCase().trim())).first();
            return slot != null;
        } catch (Exception e) {
            System.err.println("Search Slot Error: " + e.getMessage());
            return false;
        }
    }
    
    // READ - Get slot status
    public String getSlotStatus(String slotNumber) {
        try {
            MongoDatabase database = MongoDBConnection.connect();
            MongoCollection<Document> collection = database.getCollection("slots");
            
            Document slot = collection.find(Filters.eq("slotNumber", slotNumber.toUpperCase().trim())).first();
            if (slot != null) {
                return slot.getString("status");
            }
            return "NOT_FOUND";
        } catch (Exception e) {
            System.err.println("Get Slot Status Error: " + e.getMessage());
            return "ERROR";
        }
    }
    
    // DELETE - Remove slot
    public String removeSlot(String slotNumber) {
        try {
            if (slotNumber == null || slotNumber.isEmpty()) {
                return "SLOT_NUMBER_EMPTY";
            }
            
            MongoDatabase database = MongoDBConnection.connect();
            MongoCollection<Document> collection = database.getCollection("slots");
            
            // Check if slot exists
            Document slot = collection.find(Filters.eq("slotNumber", slotNumber.toUpperCase().trim())).first();
            if (slot == null) {
                return "SLOT_NOT_FOUND";
            }
            
            // Check if slot is occupied
            if ("Occupied".equals(slot.getString("status"))) {
                return "SLOT_OCCUPIED";
            }
            
            collection.deleteOne(Filters.eq("slotNumber", slotNumber.toUpperCase().trim()));
            return "SUCCESS";
        } catch (Exception e) {
            System.err.println("Remove Slot Error: " + e.getMessage());
            return "ERROR";
        }
    }
    
    // UPDATE - Update slot status
    public String updateSlotStatus(String slotNumber, String status) {
        try {
            if (!status.equals("Available") && !status.equals("Occupied")) {
                return "INVALID_STATUS";
            }
            
            MongoDatabase database = MongoDBConnection.connect();
            MongoCollection<Document> collection = database.getCollection("slots");
            
            Document slot = collection.find(Filters.eq("slotNumber", slotNumber.toUpperCase().trim())).first();
            if (slot == null) {
                return "SLOT_NOT_FOUND";
            }
            
            collection.updateOne(
                Filters.eq("slotNumber", slotNumber.toUpperCase().trim()),
                new Document("$set", new Document("status", status))
            );
            return "SUCCESS";
        } catch (Exception e) {
            System.err.println("Update Slot Status Error: " + e.getMessage());
            return "ERROR";
        }
    }
    
    // Get total slots count
    public int getTotalSlotsCount() {
        try {
            MongoDatabase database = MongoDBConnection.connect();
            MongoCollection<Document> collection = database.getCollection("slots");
            return (int) collection.countDocuments();
        } catch (Exception e) {
            System.err.println("Get Slots Count Error: " + e.getMessage());
            return 0;
        }
    }
    
    // Get available slots count
    public int getAvailableSlotsCount() {
        try {
            MongoDatabase database = MongoDBConnection.connect();
            MongoCollection<Document> collection = database.getCollection("slots");
            return (int) collection.countDocuments(Filters.eq("status", "Available"));
        } catch (Exception e) {
            System.err.println("Get Available Count Error: " + e.getMessage());
            return 0;
        }
    }
}