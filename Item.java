package SmallAuction;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;

/**
 * Entity representing an auction item, implementing the Biddable interface.
 */
public class Item implements Biddable {
    private int id;
    private String title;
    private String description;
    private double startingPrice;
    private double currentBid;
    private int sellerId;
    private int highestBidderId;
    private String status; // "ACTIVE", "SOLD", "EXPIRED"
    private Timestamp endTime;

    public Item() {
        this.status = "ACTIVE";
    }

    public Item(int id, String title, String description, double startingPrice, 
                double currentBid, int sellerId, int highestBidderId, String status, Timestamp endTime) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.startingPrice = startingPrice;
        this.currentBid = currentBid;
        this.sellerId = sellerId;
        this.highestBidderId = highestBidderId;
        this.status = (status != null) ? status : "ACTIVE";
        this.endTime = endTime;
    }

    public Item(String title, String description, double startingPrice, int sellerId, Timestamp endTime) {
        this(-1, title, description, startingPrice, startingPrice, sellerId, -1, "ACTIVE", endTime);
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void setId(int id) {
        this.id = id;
    }

    @Override
    public String getTitle() {
        return title;
    }

    @Override
    public void setTitle(String title) {
        this.title = title;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public double getStartingPrice() {
        return startingPrice;
    }

    @Override
    public void setStartingPrice(double startingPrice) {
        this.startingPrice = startingPrice;
    }

    @Override
    public double getCurrentBid() {
        return currentBid;
    }

    @Override
    public void setCurrentBid(double currentBid) {
        this.currentBid = currentBid;
    }

    @Override
    public int getSellerId() {
        return sellerId;
    }

    @Override
    public void setSellerId(int sellerId) {
        this.sellerId = sellerId;
    }

    @Override
    public int getHighestBidderId() {
        return highestBidderId;
    }

    @Override
    public void setHighestBidderId(int highestBidderId) {
        this.highestBidderId = highestBidderId;
    }

    @Override
    public String getStatus() {
        return status;
    }

    @Override
    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getEndTime() {
        return endTime;
    }

    public void setEndTime(Timestamp endTime) {
        this.endTime = endTime;
    }

    @Override
    public boolean isSold() {
        return "SOLD".equalsIgnoreCase(this.status);
    }

    @Override
    public boolean isActive() {
        if (!"ACTIVE".equalsIgnoreCase(this.status)) {
            return false;
        }
        if (endTime != null && System.currentTimeMillis() > endTime.getTime()) {
            return false;
        }
        return true;
    }

    @Override
    public boolean isExpired() {
        return "EXPIRED".equalsIgnoreCase(this.status) || 
               ("ACTIVE".equalsIgnoreCase(this.status) && endTime != null && System.currentTimeMillis() > endTime.getTime());
    }

    @Override
    public void setSold(boolean sold) {
        this.status = sold ? "SOLD" : "ACTIVE";
    }

    @Override
    public String toString() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String endsStr = (endTime != null) ? sdf.format(endTime) : "Open Ended";
        return String.format("Item #%d: '%s' | Current Bid: $%.2f | Status: %s | Seller ID: %d | Top Bidder: %s | Ends: %s",
                id, title, currentBid, status, sellerId, 
                (highestBidderId > 0 ? String.valueOf(highestBidderId) : "None"), endsStr);
    }
}