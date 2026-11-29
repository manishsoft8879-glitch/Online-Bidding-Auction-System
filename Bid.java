package SmallAuction;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;

/**
 * Entity representing an auction bid.
 */
public class Bid {
    private int id;
    private int itemId;
    private int bidderId;
    private double amount;
    private Timestamp bidTime;

    // Supplementary display fields
    private String bidderName;
    private String itemTitle;

    public Bid() {
        this.bidTime = new Timestamp(System.currentTimeMillis());
    }

    public Bid(int id, int itemId, int bidderId, double amount, Timestamp bidTime) {
        this.id = id;
        this.itemId = itemId;
        this.bidderId = bidderId;
        this.amount = amount;
        this.bidTime = (bidTime != null) ? bidTime : new Timestamp(System.currentTimeMillis());
    }

    public Bid(int itemId, int bidderId, double amount) {
        this(-1, itemId, bidderId, amount, new Timestamp(System.currentTimeMillis()));
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public int getBidderId() {
        return bidderId;
    }

    public void setBidderId(int bidderId) {
        this.bidderId = bidderId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public Timestamp getBidTime() {
        return bidTime;
    }

    public void setBidTime(Timestamp bidTime) {
        this.bidTime = bidTime;
    }

    public String getBidderName() {
        return bidderName;
    }

    public void setBidderName(String bidderName) {
        this.bidderName = bidderName;
    }

    public String getItemTitle() {
        return itemTitle;
    }

    public void setItemTitle(String itemTitle) {
        this.itemTitle = itemTitle;
    }

    @Override
    public String toString() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String timeStr = (bidTime != null) ? sdf.format(bidTime) : "Now";
        return String.format("Bid #%d [Item #%d '%s' | Bidder #%d '%s' | Amount: $%.2f | Time: %s]",
                id, itemId, (itemTitle != null ? itemTitle : "-"), 
                bidderId, (bidderName != null ? bidderName : "-"), amount, timeStr);
    }
}