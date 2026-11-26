package SmallAuction;

/**
 * Custom checked exception thrown when an invalid auction, bidding, or balance operation occurs.
 */
public class BidException extends Exception {
    private static final long serialVersionUID = 1L;

    public BidException(String message) {
        super(message);
    }

    public BidException(String message, Throwable cause) {
        super(message, cause);
    }
}