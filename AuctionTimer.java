package SmallAuction;

import java.util.List;
import java.util.concurrent.*;
import java.util.function.Consumer;

/**
 * Background timer service for monitoring auction lifecycles.
 * Periodically checks for expired auctions and notifies registered listeners.
 */
public class AuctionTimer {
    private final ItemDAO itemDAO;
    private final ScheduledExecutorService scheduler;
    private ScheduledFuture<?> monitorHandle;
    private boolean isRunning = false;

    private Consumer<Item> onAuctionExpiredListener;
    private Consumer<String> onTickLogListener;

    public AuctionTimer(ItemDAO itemDAO) {
        this.itemDAO = itemDAO;
        this.scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "AuctionTimer-Worker");
            t.setDaemon(true);
            return t;
        });
    }

    public synchronized void start(int intervalSeconds) {
        if (isRunning) return;
        isRunning = true;

        monitorHandle = scheduler.scheduleAtFixedRate(this::checkAuctions, 1, intervalSeconds, TimeUnit.SECONDS);
        log("[AuctionTimer] Started lifecycle monitor (checking every " + intervalSeconds + "s)");
    }

    public synchronized void stop() {
        if (!isRunning) return;
        isRunning = false;
        if (monitorHandle != null) {
            monitorHandle.cancel(false);
        }
        scheduler.shutdown();
        log("[AuctionTimer] Stopped monitor.");
    }

    public void checkAuctions() {
        try {
            long now = System.currentTimeMillis();
            List<Item> items = itemDAO.findAll();

            for (Item item : items) {
                if ("ACTIVE".equalsIgnoreCase(item.getStatus()) && item.getEndTime() != null) {
                    long remainingMs = item.getEndTime().getTime() - now;

                    if (remainingMs <= 0) {
                        if (item.getHighestBidderId() > 0) {
                            item.setStatus("SOLD");
                            itemDAO.update(item);
                            log(String.format("[AuctionTimer] Item #%d '%s' EXPIRED & SOLD to Bidder #%d for $%.2f",
                                    item.getId(), item.getTitle(), item.getHighestBidderId(), item.getCurrentBid()));
                        } else {
                            item.setStatus("EXPIRED");
                            itemDAO.update(item);
                            log(String.format("[AuctionTimer] Item #%d '%s' EXPIRED without bids.",
                                    item.getId(), item.getTitle()));
                        }

                        if (onAuctionExpiredListener != null) {
                            onAuctionExpiredListener.accept(item);
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[AuctionTimer] Error during check: " + e.getMessage());
        }
    }

    public void setOnAuctionExpiredListener(Consumer<Item> listener) {
        this.onAuctionExpiredListener = listener;
    }

    public void setOnTickLogListener(Consumer<String> listener) {
        this.onTickLogListener = listener;
    }

    private void log(String msg) {
        if (onTickLogListener != null) {
            onTickLogListener.accept(msg);
        } else {
            System.out.println(msg);
        }
    }

    public boolean isRunning() {
        return isRunning;
    }
}