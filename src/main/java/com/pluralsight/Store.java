package com.pluralsight;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class Store {

    // 🎨 ANSI Color Codes
    private static final String RESET = "\u001B[0m";
    private static final String BLUE = "\u001B[34m";
    private static final String RED = "\u001B[31m";
    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String CYAN = "\u001B[36m";

    public static void main(String[] args) {

        ArrayList<Product> inventory = new ArrayList<>();
        Map<String, CartItem> cart = new LinkedHashMap<>();

        loadInventory("products.csv", inventory);
        Scanner scanner = new Scanner(System.in);
        int choice = -1;

        while (choice != 3) {
            System.out.println(CYAN + "\nWelcome to the Online Store!" + RESET);
            System.out.println("1. Show Products");
            System.out.println("2. Show Cart");
            System.out.println("3. Exit");
            System.out.print("Your choice: ");

            if (scanner.hasNextInt()) {
                choice = scanner.nextInt();
                scanner.nextLine();

                if (choice == 1) {
                    displayProducts(inventory, cart, scanner);
                } else if (choice == 2) {
                    displayCart(cart, scanner);
                } else if (choice == 3) {
                    System.out.println(GREEN + "Thank you for shopping with us!" + RESET);
                } else {
                    System.out.println(YELLOW + "Please enter 1, 2, or 3." + RESET);
                }
            } else {
                String invalid = scanner.nextLine();
                System.out.println(RED + "'" + invalid + "' is not a valid number." + RESET);
            }
        }

        scanner.close();
    }

    public static void loadInventory(String fileName, ArrayList<Product> inventory) {
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    String[] parts = line.split("\\|");
                    if (parts.length >= 3) {
                        String id = parts[0].trim();
                        String name = parts[1].trim();
                        double price = Double.parseDouble(parts[2].trim());
                        inventory.add(new Product(id, name, price));
                    }
                }
            }
        } catch (Exception e) {
            System.out.println(RED + "There was an error reading the inventory file." + RESET);
        }
    }

    public static void displayProducts(ArrayList<Product> inventory, Map<String, CartItem> cart, Scanner scanner) {
        System.out.println(YELLOW + "\nAvailable Products:" + RESET);
        System.out.printf("%-8s %-35s %10s%n", "ID", "Name", "Price");
        System.out.println("---------------------------------------------------------------");

        for (Product p : inventory) {
            System.out.printf("%-8s %-35s $%8.2f%n", p.getId(), p.getName(), p.getPrice());
        }

        System.out.println("\nEnter a product ID to add to your cart, or 'X' to return:");
        String input = scanner.nextLine().trim().toUpperCase();

        if (input.equalsIgnoreCase("X")) {
            return;
        }

        Product found = findProductById(input, inventory);

        if (found == null) {
            System.out.println(RED + "Product not found." + RESET);
        } else {
            System.out.print("Enter quantity: ");
            String quantityText = scanner.nextLine().trim();
            int quantity;

            try {
                quantity = Integer.parseInt(quantityText);
                if (quantity <= 0) {
                    System.out.println(RED + "Quantity must be positive. Setting to 1." + RESET);
                    quantity = 1;
                }
            } catch (NumberFormatException e) {
                System.out.println(RED + "Invalid number. Quantity set to 1." + RESET);
                quantity = 1;
            }

            CartItem existing = cart.get(found.getId());
            if (existing == null) {
                cart.put(found.getId(), new CartItem(found, quantity));
            } else {
                existing.addQuantity(quantity);
            }

            System.out.println(GREEN + found.getName() + " (x" + quantity + ") added to your cart!" + RESET);
        }
    }

    public static void displayCart(Map<String, CartItem> cart, Scanner scanner) {
        if (cart.isEmpty()) {
            System.out.println(RED + "\nYour cart is empty." + RESET);
            return;
        }

        System.out.println(BLUE + "\nYour Shopping Cart:" + RESET);
        double total = 0.0;
        System.out.printf("%-35s %8s %10s%n", "Product", "Qty", "Total");
        System.out.println("---------------------------------------------------------------");

        for (CartItem item : cart.values()) {
            double lineTotal = item.getLineTotal();
            total += lineTotal;
            String color = item.getProduct().getName().equalsIgnoreCase("Gaming Headset") ? RED : GREEN;
            System.out.print(color);
            System.out.printf("%-35s %8d $%9.2f%n", item.getProduct().getName(), item.getQuantity(), lineTotal);
            System.out.print(RESET);
        }

        System.out.printf("---------------------------------------------------------------%nTotal: $%.2f%n", total);

        System.out.println("\nEnter 'C' to check out or 'X' to return to menu:");
        String input = scanner.nextLine().trim().toUpperCase();

        if (input.equals("C")) {
            checkOut(cart, total, scanner);
        } else if (!input.equals("X")) {
            System.out.println(YELLOW + "Returning to main menu." + RESET);
        }
    }

    public static void checkOut(Map<String, CartItem> cart, double totalAmount, Scanner scanner) {
        System.out.print("\nProceed with checkout? (Y/N): ");
        String confirm = scanner.nextLine().trim().toUpperCase();

        if (!confirm.equals("Y")) {
            System.out.println(YELLOW + "Checkout canceled." + RESET);
            return;
        }

        System.out.printf("Your total is $%.2f%n", totalAmount);

        double payment = 0;
        boolean validPayment = false;

        while (!validPayment) {
            System.out.print("Enter cash amount: ");
            if (scanner.hasNextDouble()) {
                payment = scanner.nextDouble();
                scanner.nextLine();
                if (payment >= totalAmount) {
                    validPayment = true;
                } else {
                    System.out.println(RED + "Not enough cash. Please try again." + RESET);
                }
            } else {
                String invalid = scanner.nextLine();
                System.out.println(RED + "'" + invalid + "' is not valid. Please enter a number." + RESET);
            }
        }

        double change = payment - totalAmount;
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        StringBuilder itemsTable = new StringBuilder();

        for (CartItem item : cart.values()) {
            itemsTable.append(String.format("| %-35s | %5d | $%7.2f |%n",
                    item.getProduct().getName(), item.getQuantity(), item.getLineTotal()));
        }

        String receiptText = """
                +-----------------------------------------------------+
                | PLURALSIGHT ONLINE STORE                            |
                | %s |
                +-----------------------------------------------------+
                | SALES RECEIPT                                       |
                +-----------------------------------------------------+
                | Item                                |  Qty |   Total |
                +-----------------------------------------------------+
                %s+-----------------------------------------------------+
                | TOTAL                               | $%7.2f |
                | PAID                                | $%7.2f |
                | CHANGE                              | $%7.2f |
                +-----------------------------------------------------+
                """.formatted(timestamp, itemsTable.toString(), totalAmount, payment, change);

        saveReceiptToFile(receiptText);
        System.out.println(BLUE + "\n+-----------------------------------------------------+");
        System.out.println("| PLURALSIGHT ONLINE STORE                            |");
        System.out.println("| " + timestamp + " |");
        System.out.println("+-----------------------------------------------------+");
        System.out.println("| SALES RECEIPT                                       |");
        System.out.println("+-----------------------------------------------------+");
        System.out.println("| Item                                |  Qty |   Total |");
        System.out.println("+-----------------------------------------------------+");

        for (CartItem item : cart.values()) {
            boolean isHeadset = item.getProduct().getName().equalsIgnoreCase("Gaming Headset");
            String color = isHeadset ? RED : GREEN;
            System.out.print(color);
            System.out.printf("| %-35s | %5d | $%7.2f |%n",
                    item.getProduct().getName(), item.getQuantity(), item.getLineTotal());
            System.out.print(RESET);
        }

        System.out.println(YELLOW + "+-----------------------------------------------------+" + RESET);
        System.out.printf("| %-43s | $%7.2f |%n", "TOTAL", totalAmount);
        System.out.printf("| %-43s | $%7.2f |%n", "PAID", payment);
        System.out.print(RED);
        System.out.printf("| %-43s | $%7.2f |%n", "CHANGE", change);
        System.out.print(RESET);
        System.out.println(BLUE + "+-----------------------------------------------------+" + RESET);
        System.out.println("\n" + CYAN + "COLOR LEGEND:" + RESET);
        System.out.println(GREEN + "Green" + RESET + " = Regular item");
        System.out.println(RED + "Red" + RESET + " = Special item or Change");
        System.out.println(BLUE + "Blue" + RESET + " = Headers / Titles");
        System.out.println(YELLOW + "Yellow" + RESET + " = Summary Lines\n");

        cart.clear();
        System.out.println(GREEN + "Thank you for your purchase!" + RESET);
    }

    public static void saveReceiptToFile(String content) {
        try {
            Path dir = Paths.get("Receipts");
            if (!Files.exists(dir)) {
                Files.createDirectories(dir);
            }

            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
            Path file = dir.resolve(timestamp + ".txt");

            try (BufferedWriter writer = Files.newBufferedWriter(file)) {
                writer.write(content);
            }
            System.out.println(GREEN + "Receipt saved to: " + file.toAbsolutePath() + RESET);
        } catch (Exception e) {
            System.out.println(RED + "There was an error saving the receipt." + RESET);
        }
    }


    public static Product findProductById(String id, ArrayList<Product> inventory) {
        for (Product p : inventory) {
            if (p.getId().equalsIgnoreCase(id)) {
                return p;
            }
        }
        return null;
    }
}
