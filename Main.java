import java.util.Comparator;
import java.util.Scanner;

/*
 * Pharmacy Inventory System
 * (Using Linked List, BST, Sorting & Hashing)
 *
 * Console application. All data is held in memory.
 * The Linked List (primary store), BST (ordered by ID) and Hash Table (ID index)
 * are kept in sync on every add / update / delete.
 *
 * Compile: javac Main.java
 * Run:     java Main
 */

// ---------------------------------------------------------------------------
// Medicine: one inventory record
// ---------------------------------------------------------------------------
class Medicine {
    private int medicineId;
    private String name;
    private double price;
    private int quantity;
    private String expiryDate; // MM/YYYY

    public Medicine(int medicineId, String name, double price, int quantity, String expiryDate) {
        if (medicineId <= 0) throw new IllegalArgumentException("Medicine ID must be positive.");
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Name cannot be empty.");
        if (price < 0) throw new IllegalArgumentException("Price cannot be negative.");
        if (quantity < 0) throw new IllegalArgumentException("Quantity cannot be negative.");
        if (!isValidExpiry(expiryDate)) throw new IllegalArgumentException("Expiry date must be in MM/YYYY format.");
        this.medicineId = medicineId;
        this.name = name.trim();
        this.price = price;
        this.quantity = quantity;
        this.expiryDate = expiryDate;
    }

    public static boolean isValidExpiry(String s) {
        return s != null && s.matches("(0[1-9]|1[0-2])/\\d{4}");
    }

    public int getMedicineId() { return medicineId; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public String getExpiryDate() { return expiryDate; }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Name cannot be empty.");
        this.name = name.trim();
    }

    public void setPrice(double price) {
        if (price < 0) throw new IllegalArgumentException("Price cannot be negative.");
        this.price = price;
    }

    public void setQuantity(int quantity) {
        if (quantity < 0) throw new IllegalArgumentException("Quantity cannot be negative.");
        this.quantity = quantity;
    }

    public void setExpiryDate(String expiryDate) {
        if (!isValidExpiry(expiryDate)) throw new IllegalArgumentException("Expiry date must be in MM/YYYY format.");
        this.expiryDate = expiryDate;
    }

    @Override
    public String toString() {
        return String.format("%d | %s | Rs. %.2f | Qty: %d | Expiry: %s",
                medicineId, name, price, quantity, expiryDate);
    }
}

// ---------------------------------------------------------------------------
// Linked list node
// ---------------------------------------------------------------------------
class Node {
    Medicine data;
    Node next;

    Node(Medicine data) {
        this.data = data;
    }
}

// ---------------------------------------------------------------------------
// Binary Search Tree keyed by medicine ID
// ---------------------------------------------------------------------------
class BSTNode {
    Medicine data;
    BSTNode left, right;

    BSTNode(Medicine data) {
        this.data = data;
    }
}

class MedicineBST {
    private BSTNode root;

    public void insert(Medicine m) {
        root = insert(root, m);
    }

    private BSTNode insert(BSTNode node, Medicine m) {
        if (node == null) return new BSTNode(m);
        if (m.getMedicineId() < node.data.getMedicineId()) node.left = insert(node.left, m);
        else if (m.getMedicineId() > node.data.getMedicineId()) node.right = insert(node.right, m);
        return node; // duplicate IDs are rejected earlier by PharmacyInventory
    }

    public Medicine searchById(int id) {
        BSTNode cur = root;
        while (cur != null) {
            if (id == cur.data.getMedicineId()) return cur.data;
            cur = (id < cur.data.getMedicineId()) ? cur.left : cur.right;
        }
        return null;
    }

    public void delete(int id) {
        root = delete(root, id);
    }

    private BSTNode delete(BSTNode node, int id) {
        if (node == null) return null;
        if (id < node.data.getMedicineId()) {
            node.left = delete(node.left, id);
        } else if (id > node.data.getMedicineId()) {
            node.right = delete(node.right, id);
        } else {
            if (node.left == null) return node.right;
            if (node.right == null) return node.left;
            BSTNode succ = node.right; // in-order successor
            while (succ.left != null) succ = succ.left;
            node.data = succ.data;
            node.right = delete(node.right, succ.data.getMedicineId());
        }
        return node;
    }

    public void inorderTraversal() {
        inorder(root);
    }

    private void inorder(BSTNode node) {
        if (node == null) return;
        inorder(node.left);
        System.out.println(node.data);
        inorder(node.right);
    }
}

// ---------------------------------------------------------------------------
// Hash table (separate chaining) keyed by medicine ID
// ---------------------------------------------------------------------------
class HashTable {
    private static class Entry {
        int key;
        Medicine value;
        Entry next;

        Entry(int key, Medicine value) {
            this.key = key;
            this.value = value;
        }
    }

    private Entry[] table;
    private int size;

    public HashTable() {
        this(31);
    }

    public HashTable(int capacity) {
        table = new Entry[capacity];
    }

    private int hash(int key) {
        return Math.abs(key % table.length);
    }

    public void put(int key, Medicine value) {
        if (size >= table.length * 3 / 4) resize();
        int idx = hash(key);
        for (Entry e = table[idx]; e != null; e = e.next) {
            if (e.key == key) {
                e.value = value;
                return;
            }
        }
        Entry entry = new Entry(key, value);
        entry.next = table[idx];
        table[idx] = entry;
        size++;
    }

    public Medicine get(int key) {
        for (Entry e = table[hash(key)]; e != null; e = e.next) {
            if (e.key == key) return e.value;
        }
        return null;
    }

    public boolean remove(int key) {
        int idx = hash(key);
        Entry prev = null;
        for (Entry e = table[idx]; e != null; prev = e, e = e.next) {
            if (e.key == key) {
                if (prev == null) table[idx] = e.next;
                else prev.next = e.next;
                size--;
                return true;
            }
        }
        return false;
    }

    private void resize() {
        Entry[] old = table;
        table = new Entry[old.length * 2 + 1];
        size = 0;
        for (Entry head : old) {
            for (Entry e = head; e != null; e = e.next) put(e.key, e.value);
        }
    }
}

// ---------------------------------------------------------------------------
// Sorting utilities (merge sort on the linked list)
// ---------------------------------------------------------------------------
class SortingUtility {

    public static Node sortById(Node head) {
        return mergeSort(head, Comparator.comparingInt(Medicine::getMedicineId));
    }

    public static Node sortByName(Node head) {
        return mergeSort(head, (a, b) -> a.getName().compareToIgnoreCase(b.getName()));
    }

    public static Node sortByPrice(Node head) {
        return mergeSort(head, Comparator.comparingDouble(Medicine::getPrice));
    }

    private static Node mergeSort(Node head, Comparator<Medicine> cmp) {
        if (head == null || head.next == null) return head;

        // find middle with slow/fast pointers
        Node slow = head, fast = head.next;
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
        }
        Node second = slow.next;
        slow.next = null;

        return merge(mergeSort(head, cmp), mergeSort(second, cmp), cmp);
    }

    private static Node merge(Node a, Node b, Comparator<Medicine> cmp) {
        Node dummy = new Node(null);
        Node tail = dummy;
        while (a != null && b != null) {
            if (cmp.compare(a.data, b.data) <= 0) {
                tail.next = a;
                a = a.next;
            } else {
                tail.next = b;
                b = b.next;
            }
            tail = tail.next;
        }
        tail.next = (a != null) ? a : b;
        return dummy.next;
    }
}

// ---------------------------------------------------------------------------
// PharmacyInventory: coordinates linked list, BST and hash table
// ---------------------------------------------------------------------------
class PharmacyInventory {
    private Node head;
    private final MedicineBST medicineBST = new MedicineBST();
    private final HashTable hashTable = new HashTable();

    public boolean addMedicine(Medicine m) {
        if (hashTable.get(m.getMedicineId()) != null) return false; // duplicate ID

        Node node = new Node(m);
        if (head == null) {
            head = node;
        } else {
            Node cur = head;
            while (cur.next != null) cur = cur.next;
            cur.next = node;
        }
        medicineBST.insert(m);
        hashTable.put(m.getMedicineId(), m);
        return true;
    }

    public void displayMedicines() {
        if (head == null) {
            System.out.println("Inventory is empty.");
            return;
        }
        System.out.printf("%-6s %-24s %8s %5s   %s%n", "ID", "Name", "Price", "Qty", "Expiry");
        for (Node cur = head; cur != null; cur = cur.next) {
            Medicine m = cur.data;
            System.out.printf("%-6d %-24s %8.2f %5d   %s%n",
                    m.getMedicineId(), m.getName(), m.getPrice(), m.getQuantity(), m.getExpiryDate());
        }
    }

    public Medicine searchById(int id) {
        Medicine m = hashTable.get(id);
        return (m != null) ? m : medicineBST.searchById(id);
    }

    public Medicine searchByName(String name) {
        for (Node cur = head; cur != null; cur = cur.next) {
            if (cur.data.getName().equalsIgnoreCase(name.trim())) return cur.data;
        }
        return null;
    }

    // The same Medicine object is referenced by all three structures,
    // so updating it keeps them consistent.
    public boolean updateMedicine(int id, int newQuantity) {
        Medicine m = searchById(id);
        if (m == null) return false;
        m.setQuantity(newQuantity);
        return true;
    }

    public boolean deleteMedicine(int id) {
        if (hashTable.get(id) == null) return false;

        if (head.data.getMedicineId() == id) {
            head = head.next;
        } else {
            Node cur = head;
            while (cur.next != null && cur.next.data.getMedicineId() != id) cur = cur.next;
            if (cur.next != null) cur.next = cur.next.next;
        }
        medicineBST.delete(id);
        hashTable.remove(id);
        return true;
    }

    public void sortById() { head = SortingUtility.sortById(head); }
    public void sortByName() { head = SortingUtility.sortByName(head); }
    public void sortByPrice() { head = SortingUtility.sortByPrice(head); }

    public void checkLowStock(int threshold) {
        boolean found = false;
        for (Node cur = head; cur != null; cur = cur.next) {
            Medicine m = cur.data;
            if (m.getQuantity() < threshold) {
                System.out.printf("%d | %s | Available: %d | LOW STOCK%n",
                        m.getMedicineId(), m.getName(), m.getQuantity());
                found = true;
            }
        }
        if (!found) System.out.println("No medicines below the threshold.");
    }

    public void displayInIdOrderUsingBST() {
        medicineBST.inorderTraversal();
    }
}

// ---------------------------------------------------------------------------
// Main: menu and input handling
// ---------------------------------------------------------------------------
public class Main {
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        PharmacyInventory inventory = new PharmacyInventory();
        int choice;

        do {
            printMenu();
            choice = readInt("Choice: ");
            System.out.println();

            switch (choice) {
                case 1:
                    addMedicine(inventory);
                    break;
                case 2:
                    inventory.displayMedicines();
                    break;
                case 3: {
                    int id = readInt("Enter medicine ID: ");
                    Medicine m = inventory.searchById(id);
                    System.out.println(m != null ? "Found: " + m : "Medicine not found.");
                    break;
                }
                case 4: {
                    int id = readInt("Enter medicine ID: ");
                    int qty = readInt("New quantity: ");
                    try {
                        System.out.println(inventory.updateMedicine(id, qty)
                                ? "Result: Stock updated successfully."
                                : "Result: Medicine not found.");
                    } catch (IllegalArgumentException e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                }
                case 5: {
                    int id = readInt("Enter medicine ID: ");
                    System.out.println(inventory.deleteMedicine(id)
                            ? "Result: Medicine deleted successfully."
                            : "Result: Medicine not found.");
                    break;
                }
                case 6:
                    sortMenu(inventory);
                    break;
                case 7: {
                    int threshold = readInt("Low-stock threshold: ");
                    inventory.checkLowStock(threshold);
                    break;
                }
                case 8:
                    System.out.println("Program terminated.");
                    break;
                case 9: {
                    String name = readString("Enter medicine name: ");
                    Medicine m = inventory.searchByName(name);
                    System.out.println(m != null ? "Found: " + m : "Medicine not found.");
                    break;
                }
                case 10:
                    inventory.displayInIdOrderUsingBST();
                    break;
                default:
                    System.out.println("Invalid choice. Please enter a number from the menu.");
            }
        } while (choice != 8);

        sc.close();
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("=== PHARMACY INVENTORY SYSTEM ===");
        System.out.println("1. Add Medicine  2. Display Medicines  3. Search by ID  4. Update Stock");
        System.out.println("5. Delete Medicine  6. Sort Medicines  7. Check Low Stock  8. Exit");
        System.out.println("9. Search by Name  10. Display in ID order (BST)");
        System.out.println();
    }

    private static void addMedicine(PharmacyInventory inventory) {
        int id = readInt("Medicine ID: ");
        String name = readString("Medicine name: ");
        double price = readDouble("Price: ");
        int qty = readInt("Quantity: ");
        String expiry = readString("Expiry date (MM/YYYY): ");

        try {
            Medicine m = new Medicine(id, name, price, qty, expiry);
            System.out.println(inventory.addMedicine(m)
                    ? "Result: Medicine added successfully."
                    : "Result: A medicine with this ID already exists.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void sortMenu(PharmacyInventory inventory) {
        System.out.println("Sort by: 1-ID  2-Name  3-Price");
        int c = readInt("Choice: ");
        switch (c) {
            case 1:
                inventory.sortById();
                System.out.println("Inventory sorted by medicine ID.");
                break;
            case 2:
                inventory.sortByName();
                System.out.println("Inventory sorted by medicine name.");
                break;
            case 3:
                inventory.sortByPrice();
                System.out.println("Inventory sorted by price.");
                break;
            default:
                System.out.println("Invalid sort option.");
        }
    }

    // ---- input helpers ----

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static String readString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            if (!s.isEmpty()) return s;
            System.out.println("Input cannot be empty.");
        }
    }
}
