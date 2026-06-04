package model;

public class Booking {

    private String userEmail;
    private String slotNumber;
    private String entryTime;
    private String exitTime;
    private double fee;
    private String status;

    // Constructor
    public Booking(
            String userEmail,
            String slotNumber,
            String entryTime,
            String exitTime,
            double fee,
            String status
    ) {

        this.userEmail = userEmail;
        this.slotNumber = slotNumber;
        this.entryTime = entryTime;
        this.exitTime = exitTime;
        this.fee = fee;
        this.status = status;
    }

    // Getters
    public String getUserEmail() {
        return userEmail;
    }

    public String getSlotNumber() {
        return slotNumber;
    }

    public String getEntryTime() {
        return entryTime;
    }

    public String getExitTime() {
        return exitTime;
    }

    public double getFee() {
        return fee;
    }

    public String getStatus() {
        return status;
    }
}