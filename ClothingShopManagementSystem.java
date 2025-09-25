import java.util.ArrayList;
import java.util.Scanner;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

class User {
    String username;
    String password;
    String role; // "Admin" or "Cashier"

    User(String username, String password, String role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }
}

class ClothingItem {
    int id;
    String name;
    double price;
    String category; // "Men", "Women", "Kids"
    String type;     // "Shirt", "Pants", "Dress", etc.
    String size;     // "S", "M", "L", "XL", etc.
    String color;

    ClothingItem(int id, String name, double price, String category, String type, String size, String color) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.category = category;
        this.type = type;
        this.size = size;
        this.color = color;
    }
}

class CartItem {
    ClothingItem item;
    int quantity;

    CartItem(ClothingItem item, int quantity) {
        this.item = item;
        this.quantity = quantity;
    }

    double getTotal() {
        return item.price * quantity;
    }
}

class ShoppingCart {
    ArrayList<CartItem> items = new ArrayList<>();

    void addItem(ClothingItem item, int quantity) {
        for (CartItem cartItem : items) {
            if (cartItem.item.id == item.id) {
                cartItem.quantity += quantity;
                return;
            }
        }
        items.add(new CartItem(item, quantity));
    }

    void removeItem(int itemId) {
        items.removeIf(cartItem -> cartItem.item.id == itemId);
    }

    void updateQuantity(int itemId, int newQuantity) {
        for (CartItem cartItem : items) {
            if (cartItem.item.id == itemId) {
                if (newQuantity <= 0) {
                    removeItem(itemId);
                } else {
                    cartItem.quantity = newQuantity;
                }
                return;
            }
        }
    }

    double getSubTotal() {
        double subtotal = 0;
        for (CartItem item : items) {
            subtotal += item.getTotal();
        }
        return subtotal;
    }

    void clear() {
        items.clear();
    }
}

class Bill {
    ShoppingCart cart;
    double subtotal;
    double gstRate = 0.18; // 18% GST
    double gstAmount;
    double total;

    Bill(ShoppingCart cart) {
        this.cart = cart;
        this.subtotal = cart.getSubTotal();
        this.gstAmount = subtotal * gstRate;
        this.total = subtotal + gstAmount;
    }

    void printReceipt() {
        System.out.println("\n====== CLOTHING SHOP RECEIPT ======");
        System.out.println("Item\t\tSize\tQty\tPrice\tTotal");
        System.out.println("---------------------------------------------");
        for (CartItem cartItem : cart.items) {
            System.out.printf("%-15s %s\t%d\t₹%.2f\t₹%.2f\n",
                cartItem.item.name,
                cartItem.item.size,
                cartItem.quantity,
                cartItem.item.price,
                cartItem.getTotal());
        }
        System.out.println("---------------------------------------------");
        System.out.printf("Subtotal:\t\t\t₹%.2f\n", subtotal);
        System.out.printf("GST (%.0f%%):\t\t\t₹%.2f\n", gstRate * 100, gstAmount);
        System.out.println("---------------------------------------------");
        System.out.printf("TOTAL:\t\t\t\t₹%.2f\n", total);
        System.out.println("=============================================");
        System.out.println("Thank you for shopping with us!");
    }
}
public class ClothingShopManagementSystem {
    private static ArrayList<User> users = new ArrayList<>();
    private static ArrayList<ClothingItem> clothingItems = new ArrayList<>();
    private static ArrayList<Order> dailyOrders = new ArrayList<>();
    private static double dailyEarnings = 0;

    private static ShoppingCart currentCart = new ShoppingCart();
    
    private static class Order {
        ArrayList<OrderItem> items = new ArrayList<>();
        double subtotal;
        double tax;
        double total;
        String timestamp;
        
        Order() {
            timestamp = java.time.LocalDateTime.now().toString();
        }
        
        void addItem(ClothingItem item, int quantity) {
            items.add(new OrderItem(item, quantity));
            subtotal += item.price * quantity;
            tax = subtotal * 0.12; // 12% tax
            total = subtotal + tax;
        }
        
        void finalizeOrder() {
            timestamp = java.time.LocalDateTime.now().toString();
        }
    }
    
    private static class OrderItem {
        ClothingItem item;
        int quantity;
        double itemTotal;
        
        OrderItem(ClothingItem item, int quantity) {
            this.item = item;
            this.quantity = quantity;
            this.itemTotal = item.price * quantity;
        }
    }

    public static void main(String[] args) {
        initializeUsers();
        initializeClothingItems();
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== Welcome to Clothing Shop Management System ===");
        while (true) {
            System.out.println("\nPlease select an option:");
            System.out.println("1. Staff Login");
            System.out.println("2. Customer");
            System.out.println("3. Exit");
            System.out.print("Choose an option: ");

            try {
                int choice = Integer.parseInt(scanner.nextLine());

                switch (choice) {
                    case 1:
                        staffLogin(scanner);
                        break;
                    case 2:
                        customerMenu(scanner);
                        break;
                    case 3:
                        System.out.println("Thank you for using our system. Goodbye!");
                        return;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static void staffLogin(Scanner scanner) {
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        User loggedInUser = authenticate(username, password);
        if (loggedInUser != null) {
            if (loggedInUser.role.equals("Admin")) {
                adminMenu(scanner);
            } else if (loggedInUser.role.equals("Cashier")) {
                cashierMenu(scanner);
            }
        } else {
            System.out.println("Invalid credentials. Try again.");
        }
    }

    private static void initializeUsers() {
        users.add(new User("admin", "admin123", "Admin"));
        users.add(new User("cashier", "cashier123", "Cashier"));
    }

    private static void initializeClothingItems() {
    String[] categories = {"Men", "Women", "Kids"};
    String[] sizes = {"XS", "S", "M", "L", "XL", "XXL"};
    String[] colors = {"Red", "Blue", "Green", "Black", "White", "Gray", "Yellow", "Pink"};
    
    String[] menTypes = {"T-Shirt", "Shirt", "Jeans", "Trousers", "Shorts", "Jacket", "Sweater", "Hoodie"};
    String[] womenTypes = {"Blouse", "T-Shirt", "Jeans", "Skirt", "Dress", "Jacket", "Sweater", "Leggings"};
    String[] kidsTypes = {"T-Shirt", "Shirt", "Jeans", "Shorts", "Dress", "Jacket", "Sweater"};
    
    int id = 1;

    // Men's clothing - Indian market prices (₹)
    for (String type : menTypes) {
        for (String size : sizes) {
            for (String color : colors) {
                double basePrice;
                switch (type) {
                    case "T-Shirt": basePrice = 299; break;
                    case "Shirt": basePrice = 799; break;
                    case "Jeans": basePrice = 1299; break;
                    case "Trousers": basePrice = 899; break;
                    case "Shorts": basePrice = 599; break;
                    case "Jacket": basePrice = 1999; break;
                    case "Sweater": basePrice = 999; break;
                    case "Hoodie": basePrice = 1199; break;
                    default: basePrice = 799;
                }
                clothingItems.add(new ClothingItem(
                    id++,
                    "Men's " + type,
                    basePrice + (Math.random() * 100 - 50), // Small variation
                    "Men",
                    type,
                    size,
                    color
                ));
            }
        }
    }

    // Women's clothing - Indian market prices (₹)
    for (String type : womenTypes) {
        for (String size : sizes) {
            for (String color : colors) {
                double basePrice;
                switch (type) {
                    case "Blouse": basePrice = 699; break;
                    case "T-Shirt": basePrice = 349; break;
                    case "Jeans": basePrice = 1399; break;
                    case "Skirt": basePrice = 799; break;
                    case "Dress": basePrice = 1499; break;
                    case "Jacket": basePrice = 2199; break;
                    case "Sweater": basePrice = 1099; break;
                    case "Leggings": basePrice = 499; break;
                    default: basePrice = 799;
                }
                clothingItems.add(new ClothingItem(
                    id++,
                    "Women's " + type,
                    basePrice + (Math.random() * 100 - 50),
                    "Women",
                    type,
                    size,
                    color
                ));
            }
        }
    }

    // Kids' clothing - Indian market prices (₹)
    for (String type : kidsTypes) {
        for (String size : new String[]{"XS", "S", "M", "L"}) { // Fewer sizes for kids
            for (String color : colors) {
                double basePrice;
                switch (type) {
                    case "T-Shirt": basePrice = 249; break;
                    case "Shirt": basePrice = 399; break;
                    case "Jeans": basePrice = 699; break;
                    case "Shorts": basePrice = 349; break;
                    case "Dress": basePrice = 799; break;
                    case "Jacket": basePrice = 999; break;
                    case "Sweater": basePrice = 599; break;
                    default: basePrice = 399;
                }
                clothingItems.add(new ClothingItem(
                    id++,
                    "Kids' " + type,
                    basePrice + (Math.random() * 50 - 25),
                    "Kids",
                    type,
                    size,
                    color
                ));
            }
        }
    }
}

    private static User authenticate(String username, String password) {
        for (User user : users) {
            if (user.username.equals(username) && user.password.equals(password)) {
                return user;
            }
        }
        return null;
    }

    private static void adminMenu(Scanner scanner) {
        while (true) {
            System.out.println("\n=== Admin Menu ===");
            System.out.println("1. View Inventory");
            System.out.println("2. Add Clothing Item");
            System.out.println("3. Update Clothing Item");
            System.out.println("4. Delete Clothing Item");
            System.out.println("5. View Daily Sales Summary");
            System.out.println("6. Logout");
            System.out.print("Choose an option: ");
            
            try {
                int choice = Integer.parseInt(scanner.nextLine());

                switch (choice) {
                    case 1:
                        viewInventory();
                        break;
                    case 2:
                        addClothingItem(scanner);
                        break;
                    case 3:
                        updateClothingItem(scanner);
                        break;
                    case 4:
                        deleteClothingItem(scanner);
                        break;
                    case 5:
                        viewDailySalesSummary();
                        break;
                    case 6:
                        return;
                    default:
                        System.out.println("Invalid choice. Try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static void viewInventory() {
        if (clothingItems.isEmpty()) {
            System.out.println("No items in inventory.");
            return;
        }
        
        System.out.println("\n=== Clothing Inventory ===");
        System.out.println("ID\tName\t\tPrice\tCategory\tType\tSize\tColor");
        System.out.println("------------------------------------------------------------------");
        
        for (ClothingItem item : clothingItems) {
            System.out.printf("%d\t%-15s ₹%.2f\t%s\t%s\t%s\t%s\n", 
                item.id, item.name,item.price, item.category, item.type, item.size, item.color);
        }
    }

    private static void addClothingItem(Scanner scanner) {
        System.out.print("Enter item name: ");
        String name = scanner.nextLine();
        
        System.out.print("Enter item price: ");
        double price;
        try {
            price = Double.parseDouble(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Invalid price. Item not added.");
            return;
        }
        
        System.out.println("Select category:");
        System.out.println("1. Men");
        System.out.println("2. Women");
        System.out.println("3. Kids");
        System.out.print("Enter category number: ");
        
        String category;
        try {
            int categoryChoice = Integer.parseInt(scanner.nextLine());
            switch (categoryChoice) {
                case 1: category = "Men"; break;
                case 2: category = "Women"; break;
                case 3: category = "Kids"; break;
                default:
                    System.out.println("Invalid category. Using 'Men'.");
                    category = "Men";
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Using 'Men'.");
            category = "Men";
        }
        
        System.out.print("Enter item type (e.g., T-Shirt, Jeans, Dress): ");
        String type = scanner.nextLine();
        
        System.out.print("Enter item size (XS, S, M, L, XL, XXL): ");
        String size = scanner.nextLine().toUpperCase();
        
        System.out.print("Enter item color: ");
        String color = scanner.nextLine();
        
        int id = clothingItems.isEmpty() ? 1 : clothingItems.get(clothingItems.size() - 1).id + 1;
        clothingItems.add(new ClothingItem(id, name, price, category, type, size, color));
        System.out.println("Item added successfully.");
    }

    private static void updateClothingItem(Scanner scanner) {
        viewInventory();
        System.out.print("Enter item ID to update: ");
        
        try {
            int id = Integer.parseInt(scanner.nextLine());
            
            ClothingItem itemToUpdate = null;
            for (ClothingItem item : clothingItems) {
                if (item.id == id) {
                    itemToUpdate = item;
                    break;
                }
            }
            
            if (itemToUpdate == null) {
                System.out.println("Item not found.");
                return;
            }
            
            System.out.print("Enter new name (leave empty to keep current): ");
            String name = scanner.nextLine();
            if (!name.trim().isEmpty()) {
                itemToUpdate.name = name;
            }
            
            System.out.print("Enter new price (leave empty to keep current): ");
            String priceStr = scanner.nextLine();
            if (!priceStr.trim().isEmpty()) {
                try {
                    double price = Double.parseDouble(priceStr);
                    itemToUpdate.price = price;
                } catch (NumberFormatException e) {
                    System.out.println("Invalid price. Price not updated.");
                }
            }
            
            System.out.println("Select new category (leave empty to keep current):");
            System.out.println("1. Men");
            System.out.println("2. Women");
            System.out.println("3. Kids");
            System.out.print("Enter category number: ");
            
            String categoryChoice = scanner.nextLine();
            if (!categoryChoice.trim().isEmpty()) {
                try {
                    int choice = Integer.parseInt(categoryChoice);
                    switch (choice) {
                        case 1: itemToUpdate.category = "Men"; break;
                        case 2: itemToUpdate.category = "Women"; break;
                        case 3: itemToUpdate.category = "Kids"; break;
                        default: System.out.println("Invalid category. Category not updated.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Invalid input. Category not updated.");
                }
            }
            
            System.out.print("Enter new type (leave empty to keep current): ");
            String type = scanner.nextLine();
            if (!type.trim().isEmpty()) {
                itemToUpdate.type = type;
            }
            
            System.out.print("Enter new size (leave empty to keep current): ");
            String size = scanner.nextLine();
            if (!size.trim().isEmpty()) {
                itemToUpdate.size = size.toUpperCase();
            }
            
            System.out.print("Enter new color (leave empty to keep current): ");
            String color = scanner.nextLine();
            if (!color.trim().isEmpty()) {
                itemToUpdate.color = color;
            }
            
            System.out.println("Item updated successfully.");
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid ID.");
        }
    }

    private static void deleteClothingItem(Scanner scanner) {
        viewInventory();
        System.out.print("Enter item ID to delete: ");
        
        try {
            int id = Integer.parseInt(scanner.nextLine());
            boolean removed = clothingItems.removeIf(item -> item.id == id);
            
            if (removed) {
                System.out.println("Item deleted successfully.");
            } else {
                System.out.println("Item not found.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid ID.");
        }
    }

    private static void viewDailySalesSummary() {
        if (dailyOrders.isEmpty()) {
            System.out.println("\n=== Daily Sales Summary ===");
            System.out.println("No orders recorded today.");
            return;
        }
        
        System.out.println("\n=== Daily Sales Summary ===");
        System.out.println("Total Orders: " + dailyOrders.size());
        
        // Calculate overall statistics
        double totalRevenue = 0;
        HashMap<String, Integer> itemsSold = new HashMap<>();
        HashMap<String, Double> categoryRevenue = new HashMap<>();
        HashMap<String, Integer> sizeSales = new HashMap<>();
        
        for (Order order : dailyOrders) {
            totalRevenue += order.total;
            
            for (OrderItem item : order.items) {
                // Track item counts
                itemsSold.put(item.item.name, 
                    itemsSold.getOrDefault(item.item.name, 0) + item.quantity);
                
                // Track category revenue
                categoryRevenue.put(item.item.category,
                    categoryRevenue.getOrDefault(item.item.category, 0.0) + item.itemTotal);
                
                // Track size sales
                sizeSales.put(item.item.size,
                    sizeSales.getOrDefault(item.item.size, 0) + item.quantity);
            }
        }
        
        System.out.printf("Total Revenue: ₹%.2f\n\n", totalRevenue);
        
        // Show sales by category
        System.out.println("=== Sales by Category ===");
        for (Map.Entry<String, Double> entry : categoryRevenue.entrySet()) {
            System.out.printf("%s: ₹%.2f\n", entry.getKey(), entry.getValue());
        }
        
        // Show sales by size
        System.out.println("\n=== Sales by Size ===");
        sizeSales.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .forEach(entry -> System.out.println(entry.getKey() + ": " + entry.getValue() + " units"));
        
        // Show top selling items
        System.out.println("\n=== Top Selling Items ===");
        itemsSold.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .limit(5)
            .forEach(entry -> System.out.println(entry.getKey() + ": " + entry.getValue() + " units"));
    }

    private static void cashierMenu(Scanner scanner) {
        while (true) {
            System.out.println("\n=== Cashier Menu ===");
            System.out.println("1. Process Sale");
            System.out.println("2. View Inventory");
            System.out.println("3. Logout");
            System.out.print("Choose an option: ");
            
            try {
                int choice = Integer.parseInt(scanner.nextLine());

                switch (choice) {
                    case 1:
                        processSale(scanner);
                        break;
                    case 2:
                        viewInventory();
                        break;
                    case 3:
                        return;
                    default:
                        System.out.println("Invalid choice. Try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static void processSale(Scanner scanner) {
        ShoppingCart orderCart = new ShoppingCart();
        
        while (true) {
            viewInventory();
            System.out.print("Enter item ID to add to sale (or 0 to finish): ");
            
            try {
                int id = Integer.parseInt(scanner.nextLine());
                if (id == 0) break;

                ClothingItem selectedItem = null;
                for (ClothingItem item : clothingItems) {
                    if (item.id == id) {
                        selectedItem = item;
                        break;
                    }
                }

                if (selectedItem != null) {
                    System.out.print("Enter quantity: ");
                    try {
                        int quantity = Integer.parseInt(scanner.nextLine());
                        if (quantity > 0) {
                            orderCart.addItem(selectedItem, quantity);
                            System.out.println(quantity + "x " + selectedItem.name + " added to sale.");
                        } else {
                            System.out.println("Quantity must be positive.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid quantity.");
                    }
                } else {
                    System.out.println("Invalid item ID.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
        
        if (orderCart.items.isEmpty()) {
            System.out.println("Sale cancelled - no items added.");
            return;
        }
        
        Bill bill = new Bill(orderCart);
        bill.printReceipt();
        
        System.out.println("\nConfirm sale?");
        System.out.println("1. Yes");
        System.out.println("2. No, cancel sale");
        System.out.print("Choose an option: ");

        try {
            int choice = Integer.parseInt(scanner.nextLine());
            if (choice == 1) {
                Order order = new Order();
                for (CartItem cartItem : orderCart.items) {
                    order.addItem(cartItem.item, cartItem.quantity);
                }
                order.finalizeOrder();
                
                dailyOrders.add(order);
                dailyEarnings += bill.total;
                System.out.println("Sale completed successfully!");
            } else {
                System.out.println("Sale cancelled.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Sale cancelled.");
        }
    }

    private static void customerMenu(Scanner scanner) {
        while (true) {
            System.out.println("\n=== Clothing Shop Customer Menu ===");
            System.out.println("1. Browse Clothing Items");
            System.out.println("2. Search Items");
            System.out.println("3. View Shopping Cart");
            System.out.println("4. Checkout");
            System.out.println("5. Return to Main Menu");
            System.out.print("Choose an option: ");

            try {
                int choice = Integer.parseInt(scanner.nextLine());

                switch (choice) {
                    case 1:
                        browseClothingItems(scanner);
                        break;
                    case 2:
                        searchClothingItems(scanner);
                        break;
                    case 3:
                        viewCart(scanner);
                        break;
                    case 4:
                        checkout(scanner);
                        break;
                    case 5:
                        return;
                    default:
                        System.out.println("Invalid choice. Try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static void browseClothingItems(Scanner scanner) {
        int pageSize = 10;
        int currentPage = 0;
        int totalPages = (int) Math.ceil((double) clothingItems.size() / pageSize);

        while (true) {
            System.out.printf("\n=== Clothing Items (Page %d/%d) ===\n", currentPage + 1, totalPages);
            System.out.println("ID\tName\t\tPrice\tCategory\tType\tSize\tColor");
            System.out.println("------------------------------------------------------------------");

            int start = currentPage * pageSize;
            int end = Math.min(start + pageSize, clothingItems.size());

            for (int i = start; i < end; i++) {
                ClothingItem item = clothingItems.get(i);
                System.out.printf("%d\t%-15s ₹%.2f\t%s\t%s\t%s\t%s\n", 
                item.id, item.name,item.price, item.category, item.type, item.size, item.color);

            }

            System.out.println("\n1. Next Page");
            System.out.println("2. Previous Page");
            System.out.println("3. Add Item to Cart");
            System.out.println("4. Filter Items");
            System.out.println("5. Return to Customer Menu");
            System.out.print("Choose an option: ");

            try {
                int choice = Integer.parseInt(scanner.nextLine());

                switch (choice) {
                    case 1:
                        if (currentPage < totalPages - 1) {
                            currentPage++;
                        } else {
                            System.out.println("Already on the last page.");
                        }
                        break;
                    case 2:
                        if (currentPage > 0) {
                            currentPage--;
                        } else {
                            System.out.println("Already on the first page.");
                        }
                        break;
                    case 3:
                        addItemToCart(scanner);
                        break;
                    case 4:
                        filterItems(scanner);
                        return; // Return to menu after filtering
                    case 5:
                        return;
                    default:
                        System.out.println("Invalid choice. Try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static void filterItems(Scanner scanner) {
        System.out.println("\n=== Filter Clothing Items ===");
        System.out.println("1. Filter by Category");
        System.out.println("2. Filter by Type");
        System.out.println("3. Filter by Size");
        System.out.println("4. Filter by Color");
        System.out.println("5. Filter by Price Range");
        System.out.println("6. Return to Browsing");
        System.out.print("Choose an option: ");

        try {
            int choice = Integer.parseInt(scanner.nextLine());

            switch (choice) {
                case 1:
                    filterByCategory(scanner);
                    break;
                case 2:
                    filterByType(scanner);
                    break;
                case 3:
                    filterBySize(scanner);
                    break;
                case 4:
                    filterByColor(scanner);
                    break;
                case 5:
                    filterByPrice(scanner);
                    break;
                case 6:
                    return;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        }
    }

    private static void filterByCategory(Scanner scanner) {
        System.out.println("\nSelect category:");
        System.out.println("1. Men");
        System.out.println("2. Women");
        System.out.println("3. Kids");
        System.out.print("Choose an option: ");

        try {
            int choice = Integer.parseInt(scanner.nextLine());
            String category;
            switch (choice) {
                case 1: category = "Men"; break;
                case 2: category = "Women"; break;
                case 3: category = "Kids"; break;
                default:
                    System.out.println("Invalid choice. Showing all categories.");
                    category = null;
            }

            List<ClothingItem> filteredItems = category == null ? 
                clothingItems : 
                clothingItems.stream()
                    .filter(item -> item.category.equals(category))
                    .collect(Collectors.toList());

            displayFilteredItems(filteredItems, scanner);
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Showing all categories.");
            displayFilteredItems(clothingItems, scanner);
        }
    }

    private static void filterByType(Scanner scanner) {
        System.out.print("\nEnter type to filter by (e.g., T-Shirt, Jeans, Dress): ");
        String type = scanner.nextLine().toLowerCase();

        List<ClothingItem> filteredItems = clothingItems.stream()
            .filter(item -> item.type.toLowerCase().contains(type))
            .collect(Collectors.toList());

        displayFilteredItems(filteredItems, scanner);
    }

    private static void filterBySize(Scanner scanner) {
        System.out.print("\nEnter size to filter by (XS, S, M, L, XL, XXL): ");
        String size = scanner.nextLine().toUpperCase();

        List<ClothingItem> filteredItems = clothingItems.stream()
            .filter(item -> item.size.equals(size))
            .collect(Collectors.toList());

        displayFilteredItems(filteredItems, scanner);
    }

    private static void filterByColor(Scanner scanner) {
        System.out.print("\nEnter color to filter by: ");
        String color = scanner.nextLine().toLowerCase();

        List<ClothingItem> filteredItems = clothingItems.stream()
            .filter(item -> item.color.toLowerCase().contains(color))
            .collect(Collectors.toList());

        displayFilteredItems(filteredItems, scanner);
    }

    private static void filterByPrice(Scanner scanner) {
        try {
            System.out.print("\nEnter minimum price: ");
            double min = Double.parseDouble(scanner.nextLine());
            
            System.out.print("Enter maximum price: ");
            double max = Double.parseDouble(scanner.nextLine());
            
            List<ClothingItem> filteredItems = clothingItems.stream()
                .filter(item -> item.price >= min && item.price <= max)
                .collect(Collectors.toList());
            
            displayFilteredItems(filteredItems, scanner);
        } catch (NumberFormatException e) {
            System.out.println("Invalid price input. Showing all items.");
            displayFilteredItems(clothingItems, scanner);
        }
    }

    private static void displayFilteredItems(List<ClothingItem> items, Scanner scanner) {
        if (items.isEmpty()) {
            System.out.println("No items match your filter criteria.");
            return;
        }

        System.out.println("\n=== Filtered Results ===");
        System.out.println("ID\tName\t\tPrice\tCategory\tType\tSize\tColor");
        System.out.println("------------------------------------------------------------------");

        for (ClothingItem item : items) {
                System.out.printf("%d\t%-15s ₹%.2f\t%s\t%s\t%s\t%s\n", 
                item.id, item.name,item.price, item.category, item.type, item.size, item.color);
        }

        System.out.println("\n1. Add Item to Cart");
        System.out.println("2. Apply New Filter");
        System.out.println("3. Return to Browsing");
        System.out.print("Choose an option: ");

        try {
            int choice = Integer.parseInt(scanner.nextLine());
            if (choice == 1) {
                addItemToCart(scanner);
            } else if (choice == 2) {
                filterItems(scanner);
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Returning to browsing.");
        }
    }

    private static void searchClothingItems(Scanner scanner) {
        System.out.println("\n=== Search Clothing Items ===");
        System.out.println("1. Search by Name");
        System.out.println("2. Search by ID");
        System.out.println("3. Return to Customer Menu");
        System.out.print("Choose an option: ");

        try {
            int choice = Integer.parseInt(scanner.nextLine());

            switch (choice) {
                case 1:
                    searchByName(scanner);
                    break;
                case 2:
                    searchById(scanner);
                    break;
                case 3:
                    return;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        }
    }

    private static void searchByName(Scanner scanner) {
        System.out.print("Enter item name to search: ");
        String query = scanner.nextLine().toLowerCase();

        List<ClothingItem> results = clothingItems.stream()
                .filter(p -> p.name.toLowerCase().contains(query))
                .collect(Collectors.toList());

        if (results.isEmpty()) {
            System.out.println("No items found matching your search.");
            return;
        }

        System.out.println("\n=== Search Results ===");
        System.out.println("ID\tName\t\tPrice\tCategory\tType\tSize\tColor");
        System.out.println("------------------------------------------------------------------");

        for (ClothingItem item : results) {
            System.out.printf("%d\t%-15s ₹%.2f\t%s\t%s\t%s\t%s\n", 
            item.id, item.name,item.price, item.category, item.type, item.size, item.color);        }

        System.out.println("\n1. Add Item to Cart");
        System.out.println("2. Return to Search Menu");
        System.out.print("Choose an option: ");

        try {
            int action = Integer.parseInt(scanner.nextLine());
            if (action == 1) {
                addItemToCart(scanner);
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input.");
        }
    }

    private static void searchById(Scanner scanner) {
        System.out.print("Enter item ID: ");
        try {
            int id = Integer.parseInt(scanner.nextLine());

            ClothingItem found = null;
            for (ClothingItem item : clothingItems) {
                if (item.id == id) {
                    found = item;
                    break;
                }
            }

            if (found != null) {
                System.out.println("\n=== Item Found ===");
                System.out.println("ID: " + found.id);
                System.out.println("Name: " + found.name);
                System.out.println("Price: ₹" + found.price);
                System.out.println("Category: " + found.category);
                System.out.println("Type: " + found.type);
                System.out.println("Size: " + found.size);
                System.out.println("Color: " + found.color);

                System.out.println("\n1. Add to Cart");
                System.out.println("2. Return to Search Menu");
                System.out.print("Choose an option: ");

                try {
                    int action = Integer.parseInt(scanner.nextLine());
                    if (action == 1) {
                        System.out.print("Enter quantity: ");
                        try {
                            int quantity = Integer.parseInt(scanner.nextLine());
                            if (quantity > 0) {
                                currentCart.addItem(found, quantity);
                                System.out.println(quantity + "x " + found.name + " added to cart.");
                            } else {
                                System.out.println("Quantity must be positive.");
                            }
                        } catch (NumberFormatException e) {
                            System.out.println("Invalid quantity.");
                        }
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Invalid input.");
                }
            } else {
                System.out.println("Item not found with ID: " + id);
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid item ID.");
        }
    }

    private static void addItemToCart(Scanner scanner) {
        System.out.print("Enter item ID: ");
        try {
            int id = Integer.parseInt(scanner.nextLine());

            ClothingItem found = null;
            for (ClothingItem item : clothingItems) {
                if (item.id == id) {
                    found = item;
                    break;
                }
            }

            if (found != null) {
                System.out.print("Enter quantity: ");
                try {
                    int quantity = Integer.parseInt(scanner.nextLine());
                    if (quantity > 0) {
                        currentCart.addItem(found, quantity);
                        System.out.println(quantity + "x " + found.name + " added to cart.");
                    } else {
                        System.out.println("Quantity must be positive.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Invalid quantity.");
                }
            } else {
                System.out.println("Item not found with ID: " + id);
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid item ID.");
        }
    }

    private static void viewCart(Scanner scanner) {
        while (true) {
            if (currentCart.items.isEmpty()) {
                System.out.println("Your shopping cart is empty.");
                return;
            }

            System.out.println("\n=== Your Shopping Cart ===");
            System.out.println("Item\t\tSize\tQty\tPrice\tTotal");
            System.out.println("---------------------------------------------");

            int index = 1;
            double subtotal = 0;

            for (CartItem item : currentCart.items) {
                System.out.printf("%d. %-15s %s\t%d\t ₹%.2f\t₹%.2f\n",
                    index++,
                    item.item.name,
                    item.item.size,
                    item.quantity,
                    item.item.price,
                    item.getTotal());
                subtotal += item.getTotal();
            }

            System.out.println("---------------------------------------------");
            System.out.printf("Subtotal: ₹%.2f\n", subtotal);

            System.out.println("\n1. Update Item Quantity");
            System.out.println("2. Remove Item");
            System.out.println("3. Clear Cart");
            System.out.println("4. Return to Customer Menu");
            System.out.print("Choose an option: ");

            try {
                int choice = Integer.parseInt(scanner.nextLine());

                switch (choice) {
                    case 1:
                        updateCartItemQuantity(scanner);
                        break;
                    case 2:
                        removeCartItem(scanner);
                        break;
                    case 3:
                        currentCart.clear();
                        System.out.println("Cart cleared.");
                        return;
                    case 4:
                        return;
                    default:
                        System.out.println("Invalid choice. Try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static void updateCartItemQuantity(Scanner scanner) {
        System.out.print("Enter item number to update: ");
        try {
            int index = Integer.parseInt(scanner.nextLine());

            if (index >= 1 && index <= currentCart.items.size()) {
                CartItem item = currentCart.items.get(index - 1);
                System.out.print("Enter new quantity (0 to remove): ");

                try {
                    int newQuantity = Integer.parseInt(scanner.nextLine());
                    currentCart.updateQuantity(item.item.id, newQuantity);
                    if (newQuantity > 0) {
                        System.out.println("Quantity updated.");
                    } else {
                        System.out.println("Item removed from cart.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Invalid quantity.");
                }
            } else {
                System.out.println("Invalid item number.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        }
    }

    private static void removeCartItem(Scanner scanner) {
        System.out.print("Enter item number to remove: ");
        try {
            int index = Integer.parseInt(scanner.nextLine());

            if (index >= 1 && index <= currentCart.items.size()) {
                CartItem item = currentCart.items.get(index - 1);
                currentCart.removeItem(item.item.id);
                System.out.println(item.item.name + " removed from cart.");
            } else {
                System.out.println("Invalid item number.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        }
    }

    private static void checkout(Scanner scanner) {
        if (currentCart.items.isEmpty()) {
            System.out.println("Your shopping cart is empty. Nothing to checkout.");
            return;
        }

        Bill bill = new Bill(currentCart);
        bill.printReceipt();

        System.out.println("\nConfirm purchase?");
        System.out.println("1. Yes");
        System.out.println("2. No, continue shopping");
        System.out.print("Choose an option: ");

        try {
            int choice = Integer.parseInt(scanner.nextLine());

            if (choice == 1) {
                Order order = new Order();
                for (CartItem cartItem : currentCart.items) {
                    order.addItem(cartItem.item, cartItem.quantity);
                }
                order.finalizeOrder();
                
                dailyOrders.add(order);
                dailyEarnings += bill.total;
                
                System.out.println("Thank you for your purchase!");
                currentCart.clear();
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Returning to menu.");
        }
    }
}