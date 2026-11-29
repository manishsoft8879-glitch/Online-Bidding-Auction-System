package SmallAuction;

/**
 * Interface defining the contract for any asset or item that can be placed up for auction.
 */
public interface Biddable {
    int getId();
    void setId(int id);
    
    String getTitle();
    void setTitle(String title);
    
    String getDescription();
    void setDescription(String description);
    
    double getStartingPrice();
    void setStartingPrice(double startingPrice);
    
    double getCurrentBid();
    void setCurrentBid(double currentBid);
    
    int getSellerId();
    void setSellerId(int sellerId);
    
    int getHighestBidderId();
    void setHighestBidderId(int bidderId);
    
    String getStatus();
    void setStatus(String status);
    
    boolean isSold();
    void setSold(boolean sold);
    boolean isActive();
    boolean isExpired();
}