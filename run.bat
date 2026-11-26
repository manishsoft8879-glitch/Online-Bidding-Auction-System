@echo off
REM ====================================================================
REM SmallAuction - Build & Run Script (Windows)
REM ====================================================================

echo ==========================================
echo Compiling SmallAuction Java application...
echo ==========================================

if not exist bin mkdir bin

javac -encoding UTF-8 -d bin ^
    SmallAuction\Biddable.java ^
    SmallAuction\BidException.java ^
    SmallAuction\Person.java ^
    SmallAuction\Item.java ^
    SmallAuction\Bid.java ^
    SmallAuction\DAO.java ^
    SmallAuction\DBConnection.java ^
    SmallAuction\PersonDAO.java ^
    SmallAuction\ItemDAO.java ^
    SmallAuction\BidDAO.java ^
    SmallAuction\AuctionTimer.java ^
    SmallAuction\AuctionService.java ^
    SmallAuction\AuctionApp.java

if errorlevel 1 (
    echo Compilation failed! Please check your JDK setup.
    pause
    exit /b 1
)

echo Compilation successful!
echo Launching SmallAuction console application...
echo ==========================================

java -cp bin SmallAuction.AuctionApp %*
pause