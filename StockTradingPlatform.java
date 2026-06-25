import java.util.*;
import java.text.SimpleDateFormat;

/**
 * CodeAlpha Internship - Task 2: Stock Trading Platform
 * Simulates a stock market with buy/sell operations and portfolio tracking.
 */
public class StockTradingPlatform {

    // ─── Stock ───────────────────────────────────────────────────────────────
    static class Stock {
        String symbol, name;
        double price;
        double change;

        Stock(String symbol, String name, double price) {
            this.symbol = symbol;
            this.name   = name;
            this.price  = price;
            this.change = 0;
        }

        void updatePrice() {
            double fluctuation = (Math.random() - 0.48) * price * 0.05;
            change = fluctuation;
            price  = Math.max(1, price + fluctuation);
        }

        @Override public String toString() {
            String arrow = change >= 0 ? "▲" : "▼";
            return String.format("%-6s %-25s ₹%-10.2f %s %.2f (%.2f%%)",
                    symbol, name, price, arrow, Math.abs(change),
                    (change / (price - change)) * 100);
        }
    }

    // ─── Transaction ─────────────────────────────────────────────────────────
    static class Transaction {
        String type, symbol;
        int quantity;
        double price;
        String date;

        Transaction(String type, String symbol, int qty, double price) {
            this.type     = type;
            this.symbol   = symbol;
            this.quantity = qty;
            this.price    = price;
            this.date     = new SimpleDateFormat("dd-MM-yyyy HH:mm").format(new Date());
        }

        @Override public String toString() {
            return String.format("[%s] %-4s %-6s x%-4d @ ₹%.2f  Total: ₹%.2f",
                    date, type, symbol, quantity, price, quantity * price);
        }
    }

    // ─── Portfolio ────────────────────────────────────────────────────────────
    static class Portfolio {
        String username;
        double cash;
        Map<String, Integer> holdings = new HashMap<>();
        List<Transaction> history     = new ArrayList<>();

        Portfolio(String username, double initialCash) {
            this.username = username;
            this.cash     = initialCash;
        }

        boolean buy(Stock stock, int qty) {
            double cost = stock.price * qty;
            if (cost > cash) return false;
            cash -= cost;
            holdings.merge(stock.symbol, qty, Integer::sum);
            history.add(new Transaction("BUY", stock.symbol, qty, stock.price));
            return true;
        }

        boolean sell(Stock stock, int qty) {
            int owned = holdings.getOrDefault(stock.symbol, 0);
            if (owned < qty) return false;
            cash += stock.price * qty;
            holdings.put(stock.symbol, owned - qty);
            if (holdings.get(stock.symbol) == 0) holdings.remove(stock.symbol);
            history.add(new Transaction("SELL", stock.symbol, qty, stock.price));
            return true;
        }

        double getPortfolioValue(Map<String, Stock> market) {
            double value = cash;
            for (Map.Entry<String, Integer> e : holdings.entrySet()) {
                Stock s = market.get(e.getKey());
                if (s != null) value += s.price * e.getValue();
            }
            return value;
        }
    }

    // ─── Main App ─────────────────────────────────────────────────────────────
    private Map<String, Stock> market   = new LinkedHashMap<>();
    private Portfolio          portfolio;
    private Scanner            scanner  = new Scanner(System.in);
    private static final double STARTING_CASH = 100_000.0;

    public StockTradingPlatform() {
        // Seed market with Indian stocks
        market.put("RELIANCE", new Stock("RELIANCE", "Reliance Industries Ltd",  2850.50));
        market.put("TCS",      new Stock("TCS",      "Tata Consultancy Services", 3920.75));
        market.put("INFY",     new Stock("INFY",     "Infosys Ltd",               1580.30));
        market.put("HDFCBANK", new Stock("HDFCBANK", "HDFC Bank Ltd",             1645.20));
        market.put("WIPRO",    new Stock("WIPRO",    "Wipro Ltd",                  520.40));
        market.put("ONGC",     new Stock("ONGC",     "Oil & Natural Gas Corp",     280.60));
        market.put("SBIN",     new Stock("SBIN",     "State Bank of India",        820.90));
        market.put("BAJFINANCE",new Stock("BAJFINANCE","Bajaj Finance Ltd",       7125.00));
    }

    public void run() {
        System.out.println("================================================");
        System.out.println("     STOCK TRADING PLATFORM — CodeAlpha         ");
        System.out.println("================================================");
        System.out.print("Enter your name: ");
        String name = scanner.nextLine().trim();
        portfolio = new Portfolio(name.isEmpty() ? "Trader" : name, STARTING_CASH);
        System.out.printf("Welcome, %s! Starting balance: ₹%.2f%n", portfolio.username, portfolio.cash);

        while (true) {
            System.out.println("\n--- MAIN MENU ---");
            System.out.println("1. View Market Data");
            System.out.println("2. Buy Stock");
            System.out.println("3. Sell Stock");
            System.out.println("4. View My Portfolio");
            System.out.println("5. View Transaction History");
            System.out.println("6. Refresh Market Prices");
            System.out.println("7. Exit");
            System.out.print("Choose: ");

            switch (getInt()) {
                case 1: showMarket();       break;
                case 2: buyStock();         break;
                case 3: sellStock();        break;
                case 4: showPortfolio();    break;
                case 5: showHistory();      break;
                case 6: refreshMarket();    break;
                case 7:
                    System.out.println("\nFinal Portfolio Value: ₹" +
                            String.format("%.2f", portfolio.getPortfolioValue(market)));
                    System.out.println("Thank you for trading!");
                    return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private void showMarket() {
        System.out.println("\n========== MARKET DATA ==========");
        System.out.printf("%-6s %-25s %-12s %-15s%n", "Symbol", "Company", "Price", "Change");
        System.out.println("-".repeat(65));
        for (Stock s : market.values()) System.out.println(s);
    }

    private void buyStock() {
        showMarket();
        System.out.print("Enter stock symbol to BUY: ");
        String sym = scanner.nextLine().trim().toUpperCase();
        Stock s = market.get(sym);
        if (s == null) { System.out.println("Stock not found!"); return; }

        System.out.printf("Current price: ₹%.2f | Your cash: ₹%.2f%n", s.price, portfolio.cash);
        System.out.printf("Max you can buy: %d shares%n", (int)(portfolio.cash / s.price));
        System.out.print("Quantity to buy: ");
        int qty = getInt();
        if (qty <= 0) { System.out.println("Invalid quantity."); return; }

        if (portfolio.buy(s, qty)) {
            System.out.printf("✅ Bought %d shares of %s @ ₹%.2f | Remaining cash: ₹%.2f%n",
                    qty, sym, s.price, portfolio.cash);
        } else {
            System.out.println("❌ Insufficient funds!");
        }
    }

    private void sellStock() {
        if (portfolio.holdings.isEmpty()) { System.out.println("You have no stocks to sell."); return; }
        showPortfolio();
        System.out.print("Enter stock symbol to SELL: ");
        String sym = scanner.nextLine().trim().toUpperCase();
        Stock s = market.get(sym);
        if (s == null) { System.out.println("Stock not found!"); return; }

        int owned = portfolio.holdings.getOrDefault(sym, 0);
        if (owned == 0) { System.out.println("You don't own this stock."); return; }

        System.out.printf("You own: %d shares | Price: ₹%.2f%n", owned, s.price);
        System.out.print("Quantity to sell: ");
        int qty = getInt();
        if (qty <= 0) { System.out.println("Invalid quantity."); return; }

        if (portfolio.sell(s, qty)) {
            System.out.printf("✅ Sold %d shares of %s @ ₹%.2f | Cash now: ₹%.2f%n",
                    qty, sym, s.price, portfolio.cash);
        } else {
            System.out.println("❌ You don't have enough shares!");
        }
    }

    private void showPortfolio() {
        System.out.println("\n========== MY PORTFOLIO ==========");
        System.out.printf("Trader : %s%n", portfolio.username);
        System.out.printf("Cash   : ₹%.2f%n", portfolio.cash);

        if (portfolio.holdings.isEmpty()) {
            System.out.println("No stocks held.");
        } else {
            System.out.printf("%-12s %-6s %-12s %-12s %-12s%n",
                    "Symbol", "Qty", "Curr Price", "Value", "P/L");
            System.out.println("-".repeat(60));
            for (Map.Entry<String, Integer> e : portfolio.holdings.entrySet()) {
                Stock s = market.get(e.getKey());
                if (s == null) continue;
                double value = s.price * e.getValue();
                System.out.printf("%-12s %-6d ₹%-11.2f ₹%-11.2f%n",
                        e.getKey(), e.getValue(), s.price, value);
            }
        }
        System.out.printf("Total Portfolio Value: ₹%.2f%n", portfolio.getPortfolioValue(market));
        System.out.printf("Gain/Loss from start : ₹%.2f%n",
                portfolio.getPortfolioValue(market) - STARTING_CASH);
    }

    private void showHistory() {
        if (portfolio.history.isEmpty()) { System.out.println("No transactions yet."); return; }
        System.out.println("\n========== TRANSACTION HISTORY ==========");
        for (Transaction t : portfolio.history) System.out.println(t);
    }

    private void refreshMarket() {
        for (Stock s : market.values()) s.updatePrice();
        System.out.println("✅ Market prices refreshed!");
        showMarket();
    }

    private int getInt() {
        while (true) {
            try { return Integer.parseInt(scanner.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.print("Enter a valid number: "); }
        }
    }

    public static void main(String[] args) {
        new StockTradingPlatform().run();
    }
}
