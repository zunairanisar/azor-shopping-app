package Shopping;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class ShoppingSystem {
    private Product root;
    private CartNode cartHead;
    private CartEntry[] undoStack = new CartEntry[100];
    private int top = -1;

    public Product getRoot() { return root; }
    public CartNode getCartHead() { return cartHead; }

    // --- AVL CORE LOGIC ---
    private int getHeight(Product n) { return (n == null) ? 0 : n.height; }
    private int getBalance(Product n) { return (n == null) ? 0 : getHeight(n.left) - getHeight(n.right); }

    private Product rightRotate(Product y) {
        Product x = y.left;
        Product T2 = x.right;
        x.right = y;
        y.left = T2;
        y.height = Math.max(getHeight(y.left), getHeight(y.right)) + 1;
        x.height = Math.max(getHeight(x.left), getHeight(x.right)) + 1;
        return x;
    }

    private Product leftRotate(Product x) {
        Product y = x.right;
        Product T2 = y.left;
        y.left = x;
        x.right = T2;
        x.height = Math.max(getHeight(x.left), getHeight(x.right)) + 1;
        y.height = Math.max(getHeight(y.left), getHeight(y.right)) + 1;
        return y;
    }

    // --- PRODUCT MANAGEMENT (AVL INSERT & DELETE) ---
    public void insertProduct(int id, String category, String name, int price) {
        root = insertRecursive(root, id, category, name, price);
        saveInventory();
    }

    private Product insertRecursive(Product node, int id, String category, String name, int price) {
        if (node == null) return new Product(id, category, name, price);
        if (id < node.id) node.left = insertRecursive(node.left, id, category, name, price);
        else if (id > node.id) node.right = insertRecursive(node.right, id, category, name, price);
        else return node;

        node.height = 1 + Math.max(getHeight(node.left), getHeight(node.right));
        int balance = getBalance(node);

        if (balance > 1 && id < node.left.id) return rightRotate(node);
        if (balance < -1 && id > node.right.id) return leftRotate(node);
        if (balance > 1 && id > node.left.id) {
            node.left = leftRotate(node.left);
            return rightRotate(node);
        }
        if (balance < -1 && id < node.right.id) {
            node.right = rightRotate(node.right);
            return leftRotate(node);
        }
        return node;
    }

    public void removeProduct(int id) {
        root = deleteRecursive(root, id);
        saveInventory();
    }

    private Product deleteRecursive(Product node, int id) {
        if (node == null) return node;
        if (id < node.id) node.left = deleteRecursive(node.left, id);
        else if (id > node.id) node.right = deleteRecursive(node.right, id);
        else {
            if ((node.left == null) || (node.right == null)) {
                Product temp = (node.left == null) ? node.right : node.left;
                if (temp == null) node = null;
                else node = temp;
            } else {
                Product temp = minValueNode(node.right);
                node.id = temp.id;
                node.name = temp.name;
                node.category = temp.category;
                node.price = temp.price;
                node.right = deleteRecursive(node.right, temp.id);
            }
        }
        if (node == null) return node;
        node.height = Math.max(getHeight(node.left), getHeight(node.right)) + 1;
        int balance = getBalance(node);
        if (balance > 1 && getBalance(node.left) >= 0) return rightRotate(node);
        if (balance > 1 && getBalance(node.left) < 0) {
            node.left = leftRotate(node.left);
            return rightRotate(node);
        }
        if (balance < -1 && getBalance(node.right) <= 0) return leftRotate(node);
        if (balance < -1 && getBalance(node.right) > 0) {
            node.right = rightRotate(node.right);
            return leftRotate(node);
        }
        return node;
    }

    private Product minValueNode(Product node) {
        Product current = node;
        while (current.left != null) current = current.left;
        return current;
    }

    public List<Product> getInventoryList() {
        List<Product> list = new ArrayList<>();
        inOrderCollect(root, list);
        return list;
    }

    private void inOrderCollect(Product node, List<Product> list) {
        if (node != null) {
            inOrderCollect(node.left, list);
            list.add(node);
            inOrderCollect(node.right, list);
        }
    }

    // --- FEATURE: SALES HISTORY LOGIC ---

    public void checkout(String user, String method) {
        double total = 0;
        StringBuilder itemsSummary = new StringBuilder();

        try (PrintWriter pw = new PrintWriter(new FileWriter("bill_" + user + ".txt"))) {
            pw.println("======= ShopAVL Bill =======");
            pw.println("Customer : " + user);
            pw.println("Payment  : " + method);
            CartNode temp = cartHead;
            while (temp != null) {
                double itemTotal = (double) temp.productItem.price * temp.quantity;
                total += itemTotal;
                pw.printf("%-20s x%-3d Rs. %,d%n", temp.productItem.name, temp.quantity, (long) itemTotal);

                // History ke liye summary
                itemsSummary.append(temp.productItem.name).append(" (x").append(temp.quantity).append(") ");

                temp = temp.next;
            }
            pw.printf("Total    : Rs. %,.0f%n", total);

            // Sales history file mein save karein
            saveToSalesHistory(user, itemsSummary.toString(), total, method);

            cartHead = null;
            top = -1;
        } catch (IOException e) {
            System.out.println("Error during checkout.");
        }
    }

    private void saveToSalesHistory(String user, String summary, double total, String method) {
        try (PrintWriter pw = new PrintWriter(new FileWriter("sales_history.txt", true))) {
            String date = new java.util.Date().toString();
            pw.println(date + " | User: " + user + " | Items: " + summary + " | Total: Rs. " + total + " | Payment: " + method);
        } catch (IOException e) {
            System.out.println("Error saving sales history.");
        }
    }

    public List<String> getSalesHistory() {
        List<String> history = new ArrayList<>();
        File f = new File("sales_history.txt");
        if (!f.exists()) return history;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                history.add(line);
            }
        } catch (IOException e) { }
        return history;
    }

    // --- DASHBOARD STATS METHODS ---
    public int getTotalProductCount() {
        return getInventoryList().size();
    }

    public double getAveragePrice() {
        List<Product> list = getInventoryList();
        if (list.isEmpty()) return 0;
        double sum = 0;
        for (Product p : list) sum += p.price;
        return sum / list.size();
    }

    public int getMaxPrice() {
        List<Product> list = getInventoryList();
        if (list.isEmpty()) return 0;
        int max = 0;
        for (Product p : list) if (p.price > max) max = p.price;
        return max;
    }

    // --- SEARCH & DISPLAY ---
    public Product searchById(Product node, int id) {
        if (node == null || node.id == id) return node;
        if (id < node.id) return searchById(node.left, id);
        return searchById(node.right, id);
    }

    public void displayProducts() { inOrder(root); }
    private void inOrder(Product node) {
        if (node != null) {
            inOrder(node.left);
            node.displayProduct();
            inOrder(node.right);
        }
    }

    // --- CART LOGIC ---
    public void addToCart(int productId, int qty) {
        Product p = searchById(root, productId);
        if (p == null) return;
        CartNode temp = cartHead;
        while (temp != null) {
            if (temp.productItem.id == productId) { temp.quantity += qty; return; }
            temp = temp.next;
        }
        CartNode newNode = new CartNode(p, qty);
        if (cartHead == null) cartHead = newNode;
        else {
            temp = cartHead;
            while (temp.next != null) temp = temp.next;
            temp.next = newNode;
        }
        if (top < 99) undoStack[++top] = new CartEntry(productId, qty);
    }

    public void removeFromCart(int productId) {
        if (cartHead == null) return;
        if (cartHead.productItem.id == productId) {
            if (cartHead.quantity > 1) cartHead.quantity--; else cartHead = cartHead.next;
            return;
        }
        CartNode temp = cartHead;
        while (temp.next != null) {
            if (temp.next.productItem.id == productId) {
                if (temp.next.quantity > 1) temp.next.quantity--; else temp.next = temp.next.next;
                return;
            }
            temp = temp.next;
        }
    }

    public void undoCart() {
        if (top == -1 || cartHead == null) return;
        removeFromCart(undoStack[top].productId);
        top--;
    }

    public boolean isCartEmpty() { return cartHead == null; }

    public int getQuantity(int productId) {
        CartNode temp = cartHead;
        while (temp != null) {
            if (temp.productItem.id == productId) return temp.quantity;
            temp = temp.next;
        }
        return 0;
    }

    // --- FILE I/O ---
    public void saveInventory() {
        try (PrintWriter pw = new PrintWriter(new FileWriter("inventory.txt"))) {
            for (Product p : getInventoryList()) pw.println(p.id + "," + p.category + "," + p.name + "," + p.price);
        } catch (IOException e) { }
    }

    public boolean loadInventory() {
        File f = new File("inventory.txt");
        if (!f.exists()) return false;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 4) {
                    root = insertRecursive(root, Integer.parseInt(parts[0].trim()), parts[1].trim(), parts[2].trim(), Integer.parseInt(parts[3].trim()));
                }
            }
            return true;
        } catch (Exception e) { return false; }
    }

    public void saveUsers(List<User> users) {
        try (PrintWriter pw = new PrintWriter(new FileWriter("users.txt"))) {
            for (User u : users) pw.println(u.getUsername() + "," + u.getPassword() + "," + u.getRole());
        } catch (IOException e) { }
    }

    public boolean loadUsers(List<User> users) {
        File f = new File("users.txt");
        if (!f.exists()) return false;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3) users.add(new User(parts[0].trim(), parts[1].trim(), parts[2].trim()));
            }
            return true;
        } catch (Exception e) { return false; }
    }

    public void findAndPrintProduct(int id) {
        Product p = searchById(root, id);
        if (p == null) {
            System.out.println("Product not found!");
        } else {
            System.out.println("\n--- PRODUCT DETAILS ---");
            p.displayProduct();
        }
    }

    public void displayProductsByCategory(String category) {
        displayByCategory(root, category);
    }

    private void displayByCategory(Product node, String category) {
        if (node != null) {
            displayByCategory(node.left, category);
            if (node.category.equalsIgnoreCase(category)) {
                node.displayProduct();
            }
            displayByCategory(node.right, category);
        }
    }

    public void displayCart() {
        if (cartHead == null) {
            System.out.println("Cart is empty!");
            return;
        }
        CartNode temp = cartHead;
        double total = 0;
        System.out.println("\n======= YOUR CART =======");
        while (temp != null) {
            double itemTotal = temp.productItem.price * temp.quantity;
            System.out.printf("%-20s x%-3d Rs. %-10.0f%n", temp.productItem.name, temp.quantity, itemTotal);
            total += itemTotal;
            temp = temp.next;
        }
        System.out.println("----------------------------");
        System.out.println("TOTAL = Rs. " + total);
    }

    public List<Product> getAllProducts() {
        List<Product> list = new ArrayList<>();
        inOrderCollect(root, list);
        return list;
    }

    public void updateProduct(int id, String newCategory, String newName, int newPrice) {
        Product p = searchById(root, id);
        if (p != null) {
            p.category = newCategory;
            p.name = newName;
            p.price = newPrice;
            saveInventory();
        }
    }
}