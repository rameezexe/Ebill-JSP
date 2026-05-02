package com.ebill.thread;

import com.ebill.dao.BillDAO;
import com.ebill.model.Bill;

import java.sql.SQLException;
import java.util.List;

/**
 * Thread class for concurrent bill generation.
 * US004 - Each bill generation happens in a separate thread.
 *
 * This thread fetches and prints bills for a specific customer
 * concurrently without waiting for other customer bill generation.
 */
public class BillGeneratorThread extends Thread {

    private long consumerId;
    private List<Bill> generatedBills;
    private String resultMessage;
    private boolean success;

    public BillGeneratorThread(long consumerId) {
        this.consumerId = consumerId;
        this.success = false;
        // Set thread name for identification
        this.setName("BillGenerator-" + consumerId);
    }

    @Override
    public void run() {
        System.out.println("[Thread " + getName() + "] Starting bill generation for Consumer ID: " + consumerId);

        try {
            BillDAO billDAO = new BillDAO();
            generatedBills = billDAO.getBillsByConsumerId(consumerId);

            if (generatedBills != null && !generatedBills.isEmpty()) {
                success = true;
                StringBuilder sb = new StringBuilder();
                sb.append("[Thread ").append(getName()).append("] Found ")
                  .append(generatedBills.size()).append(" bill(s) for Consumer ID: ").append(consumerId).append("\n");

                sb.append(String.format("%-8s %-16s %-8s %-12s %-12s %-8s %-12s %-12s %-8s%n",
                        "BillID", "ConsumerID", "BillNo", "BillDate", "DueDate", "Units", "DueAmt", "PayableAmt", "Status"));
                sb.append("-".repeat(100)).append("\n");

                for (Bill bill : generatedBills) {
                    sb.append(String.format("%-8d %-16d %-8d %-12s %-12s %-8d %-12.2f %-12.2f %-8s%n",
                            bill.getBillId(), bill.getConsumerId(), bill.getBillNumber(),
                            bill.getBillDate(), bill.getDueDate(), bill.getUnitsConsumed(),
                            bill.getDueAmount(), bill.getPayableAmount(), bill.getStatus()));
                }

                resultMessage = sb.toString();
                System.out.println(resultMessage);
            } else {
                success = false;
                resultMessage = "No Such Customer Exist with the Given Customer Id.";
                System.out.println("[Thread " + getName() + "] " + resultMessage);
            }

        } catch (SQLException e) {
            success = false;
            resultMessage = "Error generating bills: " + e.getMessage();
            System.err.println("[Thread " + getName() + "] " + resultMessage);
        }

        System.out.println("[Thread " + getName() + "] Bill generation completed for Consumer ID: " + consumerId);
    }

    // Getters for retrieving results after thread completes
    public List<Bill> getGeneratedBills() { return generatedBills; }
    public String getResultMessage() { return resultMessage; }
    public boolean isSuccess() { return success; }
    public long getConsumerId() { return consumerId; }
}
