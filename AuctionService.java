package SmallAuction;

import java.sql.Timestamp;
import java.util.List;

/**
 * Service Layer coordinating transactions and enforcing auction business logic.
 */
public class AuctionService {
    private final PersonDAO personDAO;
    private final ItemDAO itemDAO;
    private final BidDAO bidDAO;
    private final AuctionTimer auctionTimer;

    public static final double MIN_BID_INCREMENT = 1.00;

    public AuctionService(PersonDAO personDAO, ItemDAO itemDAO, BidDAO bidDAO) {
        this.personDAO = personDAO;
        this.itemDAO = itemDAO;
        this.bidDAO = bidDAO;
        this.auctionTimer = new AuctionTimer(itemDAO);
        
        this.auctionTimer.setOnAuctionExpiredListener(this::onAuctionExpired);
    }

    public void startTimer() {
        auctionTimer.start(2);
    }

    public void stopTimer() {
        auctionTimer.stop();
    }

    public synchronized Bid placeBid(int itemId, int bidderId, double amount) throws BidException {
        Item item = itemDAO.findById(itemId);
        if (item == null) {
            throw new BidException("Item with ID #" + itemId + " was not found in the catalog.");
        }

        if (!item.isActive()) {
            throw new BidException("Cannot bid on Item #" + itemId + ": Auction is already " + item.getStatus() + ".");
        }

        if (item.getEndTime() != null && System.currentTimeMillis() > item.getEndTime().getTime()) {
            item.setStatus("EXPIRED");
            itemDAO.update(item);
            throw new BidException("Cannot bid on Item #" + itemId + ": Auction time has expired.");
        }

        if (item.getSellerId() == bidderId) {
            throw new BidException("Forbidden: Seller (User #" + bidderId + ") cannot bid on their own item.");
        }

        Person bidder = personDAO.findById(bidderId);
        if (bidder == null) {
            throw new BidException("Bidder with ID #" + bidderId + " does not exist in the system.");
        }

        double minRequired = item.getCurrentBid() + MIN_BID_INCREMENT;
        if (item.getHighestBidderId() <= 0 && amount >= item.getStartingPrice()) {
            minRequired = item.getStartingPrice();
        }

        if (amount < minRequired) {
            throw new BidException(String.format(
                    "Bid amount $%.2f is too low. Current bid is $%.2f. Minimum required bid is $%.2f.",
                    amount, item.getCurrentBid(), minRequired));
        }

        if (bidder.getBalance() < amount) {
            throw new BidException(String.format(
                    "Insufficient balance: User '%s' has $%.2f available, but bid requires $%.2f.",
                    bidder.getUsername(), bidder.getBalance(), amount));
        }

        // Refund previous top bidder if different
        if (item.getHighestBidderId() > 0 && item.getHighestBidderId() != bidderId) {
            Person previousBidder = personDAO.findById(item.getHighestBidderId());
            if (previousBidder != null) {
                previousBidder.addBalance(item.getCurrentBid());
                personDAO.update(previousBidder);
            }
        }

        if (item.getHighestBidderId() == bidderId) {
            double difference = amount - item.getCurrentBid();
            bidder.deductBalance(difference);
        } else {
            bidder.deductBalance(amount);
        }
        personDAO.update(bidder);

        item.setCurrentBid(amount);
        item.setHighestBidderId(bidderId);
        itemDAO.update(item);

        Bid bid = new Bid(itemId, bidderId, amount);
        bid.setBidderName(bidder.getUsername());
        bid.setItemTitle(item.getTitle());
        bidDAO.insert(bid);

        return bid;
    }

    public Item createItem(String title, String description, double startingPrice, 
                           int sellerId, int durationMinutes) throws BidException {
        if (title == null || title.trim().isEmpty()) {
            throw new BidException("Item title cannot be empty.");
        }
        if (startingPrice <= 0) {
            throw new BidException("Starting price must be greater than $0.00.");
        }
        Person seller = personDAO.findById(sellerId);
        if (seller == null) {
            throw new BidException("Seller ID #" + sellerId + " does not exist.");
        }

        long endMillis = System.currentTimeMillis() + ((long) durationMinutes * 60 * 1000);
        Item item = new Item(title.trim(), description != null ? description.trim() : "", 
                startingPrice, sellerId, new Timestamp(endMillis));
        itemDAO.insert(item);
        return item;
    }

    public synchronized boolean closeAuction(int itemId) throws BidException {
        Item item = itemDAO.findById(itemId);
        if (item == null) {
            throw new BidException("Item #" + itemId + " not found.");
        }
        if (!item.isActive()) {
            throw new BidException("Item #" + itemId + " is already closed with status: " + item.getStatus());
        }

        if (item.getHighestBidderId() > 0) {
            item.setStatus("SOLD");
            itemDAO.update(item);

            Person seller = personDAO.findById(item.getSellerId());
            if (seller != null) {
                seller.addBalance(item.getCurrentBid());
                personDAO.update(seller);
            }
            return true;
        } else {
            item.setStatus("EXPIRED");
            itemDAO.update(item);
            return false;
        }
    }

    private void onAuctionExpired(Item item) {
        if ("SOLD".equalsIgnoreCase(item.getStatus()) && item.getHighestBidderId() > 0) {
            Person seller = personDAO.findById(item.getSellerId());
            if (seller != null) {
                seller.addBalance(item.getCurrentBid());
                personDAO.update(seller);
            }
        }
    }

    public Person registerPerson(String username, String email, double initialBalance) throws BidException {
        if (username == null || username.trim().isEmpty()) {
            throw new BidException("Username cannot be empty.");
        }
        if (email == null || !email.contains("@")) {
            throw new BidException("Invalid email format: " + email);
        }
        if (initialBalance < 0) {
            throw new BidException("Initial balance cannot be negative.");
        }
        if (personDAO.findByUsername(username) != null) {
            throw new BidException("Username '" + username + "' is already taken.");
        }

        Person p = new Person(username.trim(), email.trim(), initialBalance);
        personDAO.insert(p);
        return p;
    }

    public Person depositFunds(int personId, double amount) throws BidException {
        if (amount <= 0) {
            throw new BidException("Deposit amount must be positive.");
        }
        Person p = personDAO.findById(personId);
        if (p == null) {
            throw new BidException("Person #" + personId + " not found.");
        }
        p.addBalance(amount);
        personDAO.update(p);
        return p;
    }

    public List<Item> getActiveAuctions() {
        return itemDAO.findActiveItems();
    }

    public List<Item> getAllAuctions() {
        return itemDAO.findAll();
    }

    public List<Bid> getBidsForItem(int itemId) {
        return bidDAO.findByItem(itemId);
    }

    public List<Person> getAllUsers() {
        return personDAO.findAll();
    }

    public Person getUser(int id) {
        return personDAO.findById(id);
    }

    public Item getItem(int id) {
        return itemDAO.findById(id);
    }

    public AuctionTimer getAuctionTimer() {
        return auctionTimer;
    }
}