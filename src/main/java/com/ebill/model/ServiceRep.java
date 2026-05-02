package com.ebill.model;

/**
 * Model class representing a Service Representative.
 */
public class ServiceRep {
    private int repId;
    private String repName;
    private String userId;
    private String password;

    public ServiceRep() {}

    public int getRepId() { return repId; }
    public void setRepId(int repId) { this.repId = repId; }
    public String getRepName() { return repName; }
    public void setRepName(String repName) { this.repName = repName; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
