package com.ebill.model;

/**
 * Model class representing a Complaint in the E-Bill Management system.
 * US003 - Inheritance: Complaint extends Consumer (Single Inheritance).
 *
 * Inherits consumerNumber, customerName, address, and mobileNumber from Consumer.
 * Adds complaint-specific fields: complaintId, complaintType, category, landmark, problem.
 */
public class Complaint extends Consumer {
    private int complaintId;
    private String complaintType;
    private String category;
    private String landmark;
    private String problem;
    private String status;
    private String assignedTeam;
    private java.sql.Timestamp createdDate;

    public Complaint() {
        super();
    }

    /**
     * Constructor using inherited fields from Consumer and complaint-specific fields.
     */
    public Complaint(String complaintType, String category, String landmark, String customerName,
                     String problem, long consumerNumber, String address, String mobileNumber) {
        // Call parent Consumer constructor for shared fields
        super(consumerNumber, customerName, address, mobileNumber);
        this.complaintType = complaintType;
        this.category = category;
        this.landmark = landmark;
        this.problem = problem;
    }

    // Getters and Setters for complaint-specific fields
    public int getComplaintId() { return complaintId; }
    public void setComplaintId(int complaintId) { this.complaintId = complaintId; }

    public String getComplaintType() { return complaintType; }
    public void setComplaintType(String complaintType) { this.complaintType = complaintType; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getLandmark() { return landmark; }
    public void setLandmark(String landmark) { this.landmark = landmark; }

    public String getProblem() { return problem; }
    public void setProblem(String problem) { this.problem = problem; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getAssignedTeam() { return assignedTeam; }
    public void setAssignedTeam(String assignedTeam) { this.assignedTeam = assignedTeam; }

    public java.sql.Timestamp getCreatedDate() { return createdDate; }
    public void setCreatedDate(java.sql.Timestamp createdDate) { this.createdDate = createdDate; }

    @Override
    public String toString() {
        return "Complaint{" +
                "complaintId=" + complaintId +
                ", complaintType='" + complaintType + '\'' +
                ", category='" + category + '\'' +
                ", landmark='" + landmark + '\'' +
                ", customerName='" + getCustomerName() + '\'' +
                ", problem='" + problem + '\'' +
                ", consumerNumber=" + getConsumerNumber() +
                ", address='" + getAddress() + '\'' +
                ", mobileNumber='" + getMobileNumber() + '\'' +
                '}';
    }
}
