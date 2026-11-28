#!/usr/bin/env bash
# ====================================================================
# SmallAuction - Build & Run Script (Linux / macOS)
# ====================================================================

set -e

DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" >/dev/null 2>&1 && pwd )"
cd "$DIR/.."

echo "=========================================="
echo "Compiling SmallAuction Java application..."
echo "=========================================="

mkdir -p bin

javac -encoding UTF-8 -d bin \
    SmallAuction/Biddable.java \
    SmallAuction/BidException.java \
    SmallAuction/Person.java \
    SmallAuction/Item.java \
    SmallAuction/Bid.java \
    SmallAuction/DAO.java \
    SmallAuction/DBConnection.java \
    SmallAuction/PersonDAO.java \
    SmallAuction/ItemDAO.java \
    SmallAuction/BidDAO.java \
    SmallAuction/AuctionTimer.java \
    SmallAuction/AuctionService.java \
    SmallAuction/AuctionApp.java

echo "Compilation successful!"
echo "Launching SmallAuction console application..."
echo "=========================================="

java -cp bin SmallAuction.AuctionApp "$@"