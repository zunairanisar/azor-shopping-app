package Shopping;

import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    private static ShoppingSystem system = new ShoppingSystem();
    private static Scanner sc = new Scanner(System.in);
    private static ArrayList<User> userList = new ArrayList<>();
    private static boolean loggedIn = false;
    private static User currentUser = null;

    public static void main(String[] args) {
        userList.add(new User("admin", "123", "admin"));

        loadData();

        System.out.println("======= SHOPPING SYSTEM =======");

        while (true) {
            if (!loggedIn) {
                System.out.println("\n1. Login\n2. Register\n3. Exit");
                System.out.print("Choice: ");
                if(!sc.hasNextInt()) { sc.next(); continue; }
                int ch = sc.nextInt(); sc.nextLine();
                if (ch == 1) login();
                else if (ch == 2) register();
                else break;
            } else {
                if (currentUser.getRole().equals("admin")) adminMenu();
                else userMenu();
            }
        }
    }

    private static void userMenu() {
        System.out.println("\n--- USER MENU (" + currentUser.getUsername() + ") ---");
        System.out.println("1. View All Products\n2. Shop by Category\n3. Search Product by ID\n4. View Cart & Checkout\n5. Undo Last Action\n6. Logout");
        System.out.print("Choice: ");
        if(!sc.hasNextInt()) { sc.next(); return; }
        int choice = sc.nextInt();

        switch (choice) {
            case 1: system.displayProducts(); break;
            case 2: shopByCategory(); break;
            case 3:
                System.out.print("Enter ID: ");
                system.findAndPrintProduct(sc.nextInt());
                break;
            case 4:
                system.displayCart();
                if (system.isCartEmpty()) break;
                System.out.print("\nCheckout? (1=Yes, 0=No): ");
                if(sc.nextInt() == 1) {
                    System.out.print("Select Payment (1. COD, 2. Card): ");
                    int payPick = sc.nextInt();
                    String method = (payPick == 2) ? "Card" : "Cash";
                    system.checkout(currentUser.getUsername(), method);
                }
                break;
            case 5: system.undoCart(); break;
            case 6: loggedIn = false; break;
        }
    }

    private static void adminMenu() {
        System.out.println("\n--- ADMIN PANEL ---");
        System.out.println("1. View All Inventory");
        System.out.println("2. Add New Product (AVL Insert)");
        System.out.println("3. Delete Product (AVL Delete)");
        System.out.println("4. Logout");
        System.out.print("Choice: ");

        int choice = sc.nextInt();
        sc.nextLine();

        switch (choice) {
            case 1: system.displayProducts(); break;
            case 2:
                System.out.print("Enter New Product ID: ");
                int id = sc.nextInt(); sc.nextLine();
                System.out.print("Enter Category: ");
                String cat = sc.nextLine();
                System.out.print("Enter Name: ");
                String name = sc.nextLine();
                System.out.print("Enter Price: ");
                int price = sc.nextInt();
                system.insertProduct(id, cat, name, price);
                System.out.println("Product Added and AVL Tree Balanced!");
                break;
            case 3:
                System.out.print("Enter Product ID to Delete: ");
                int delId = sc.nextInt();
                system.removeProduct(delId);
                System.out.println("Product Removed and AVL Tree Re-balanced!");
                break;
            case 4: loggedIn = false; break;
            default: System.out.println("Invalid choice!");
        }
    }

    private static void shopByCategory() {
        System.out.println("\n--- SELECT CATEGORY ---");
        System.out.println("1. Men Clothes\n2. Men Accessories\n3. Women Clothes\n4. Women Accessories");
        System.out.print("Choice: ");
        int catNum = sc.nextInt();
        String catStr = "";
        switch(catNum) {
            case 1: catStr = "Men_Clothes"; break;
            case 2: catStr = "Men_Accessories"; break;
            case 3: catStr = "Women_Clothes"; break;
            case 4: catStr = "Women_Accessories"; break;
            default: System.out.println("Invalid!"); return;
        }
        system.displayProductsByCategory(catStr);
        System.out.print("\nEnter ID to Add to Cart (0 to go back): ");
        int id = sc.nextInt();
        if(id != 0) {
            System.out.print("Quantity: ");
            system.addToCart(id, sc.nextInt());
        }
    }

    private static void login() {
        System.out.print("Username: "); String u = sc.nextLine();
        System.out.print("Password: "); String p = sc.nextLine();
        for(User user : userList) {
            if(user.getUsername().equals(u) && user.getPassword().equals(p)) {
                currentUser = user;
                loggedIn = true;
                System.out.println("Welcome " + u);
                return;
            }
        }
        System.out.println("Invalid Credentials!");
    }

    private static void register() {
        System.out.print("New Username: "); String u = sc.nextLine();
        System.out.print("New Password: "); String p = sc.nextLine();
        userList.add(new User(u, p, "user"));
        System.out.println("Registered! Please login.");
    }

    private static void loadData() {
        // --- Men Clothes ---
        system.insertProduct(4007, "Men_Clothes", "T Shirt", 1200);
        system.insertProduct(4056, "Men_Clothes", "Cotton_Shirt", 1000);
        system.insertProduct(5126, "Men_Clothes", "Formal Shirt", 1800);
        system.insertProduct(1002, "Men_Clothes", "Cotton_Trouser", 1000);
        system.insertProduct(1566, "Men_Clothes", "Denim_Jeans", 1500);
        system.insertProduct(5661, "Men_Clothes", "Formal_Pant", 2000);

        // --- Men Accessories ---
        system.insertProduct(3261, "Men_Accessories", "Watch", 2000);
        system.insertProduct(6123, "Men_Accessories", "Premium_Watch", 3000);
        system.insertProduct(3142, "Men_Accessories", "Belt", 1000);
        system.insertProduct(7248, "Men_Accessories", "Tie", 800);
        system.insertProduct(5788, "Men_Accessories", "Wallet", 12500);
        system.insertProduct(7480, "Men_Accessories", "Perfume", 2800);
        system.insertProduct(5140, "Men_Accessories", "Glasses", 2500);

        // --- Women Clothes ---
        system.insertProduct(3441, "Women_Clothes", "Long Frock", 2800);
        system.insertProduct(5177, "Women_Clothes", "T-Shirt", 1800);
        system.insertProduct(4188, "Women_Clothes", "Denim_Jeans", 1500);
        system.insertProduct(6233, "Women_Clothes", "Button down shirt", 2000);

        // --- Women Accessories (Added from image) ---
        system.insertProduct(5721, "Women_Accessories", "Watch", 3000);
        system.insertProduct(6231, "Women_Accessories", "Glasses", 2500);
        system.insertProduct(5233, "Women_Accessories", "Wallet", 1500);
        system.insertProduct(2713, "Women_Accessories", "Hand-bag", 2500);
    } }