package model;

public class Slot {

    private String slotNumber;
    private String status;

    // Constructor
    public Slot(String slotNumber, String status) {

        this.slotNumber = slotNumber;
        this.status = status;
    }

    // Getters
    public String getSlotNumber() {
        return slotNumber;
    }

    public String getStatus() {
        return status;
    }
}