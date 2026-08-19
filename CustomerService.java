import java.io.*;
import java.util.*;

public class CustomerService {

    // Customer class
    static class Customer {
        int customerId;
        String name;
        String mobile;
        String whatsappNumber;
        String email;
        String address;
        String notes;
        double creditLimit;
        double openingBalance;

        Customer(int customerId, String name, String mobile,
                 String whatsappNumber, String email, String address,
                 String notes, double creditLimit, double openingBalance) {

            this.customerId = customerId;
            this.name = name;
            this.mobile = mobile;
            this.whatsappNumber = whatsappNumber;
            this.email = email;
            this.address = address;
            this.notes = notes;
            this.creditLimit = creditLimit;
            this.openingBalance = openingBalance;
        }

        @Override
        public String toString() {
            return "\nCustomer ID: " + customerId +
                    "\nName: " + name +
                    "\nMobile: " + mobile +
                    "\nWhatsApp: " + whatsappNumber +
                    "\nEmail: " + email +
                    "\nAddress: " + address +
                    "\nNotes: " + notes +
                    "\nCredit Limit: " + creditLimit +
                    "\nOpening Balance: " + openingBalance +
                    "\n-----------------------------";
        }
    }

    static ArrayList<Customer> customers = new ArrayList<>();
    static int nextId = 1;

    // Add Customer
    static void addCustomer(String name, String mobile,
                            String whatsapp, String email,
                            String address, String notes,
                            double creditLimit,
                            double openingBalance) {

        Customer customer = new Customer(
                nextId++,
                name,
                mobile,
                whatsapp,
                email,
                address,
                notes,
                creditLimit,
                openingBalance
        );

        customers.add(customer);

        System.out.println("Customer added successfully!");
        System.out.println("Customer ID: " + customer.customerId);
    }

    // Find customer
    static Customer findCustomer(int id) {

        for (Customer customer : customers) {
            if (customer.customerId == id) {
                return customer;
            }
        }

        return null;
    }

    // Update Customer
    static void updateCustomer(int id, String name,
                               String mobile, String whatsapp,
                               String email, String address,
                               String notes, double creditLimit,
                               double openingBalance) {

        Customer customer = findCustomer(id);

        if (customer == null) {
            System.out.println("Customer not found.");
            return;
        }

        customer.name = name;
        customer.mobile = mobile;
        customer.whatsappNumber = whatsapp;
        customer.email = email;
        customer.address = address;
        customer.notes = notes;
        customer.creditLimit = creditLimit;
        customer.openingBalance = openingBalance;

        System.out.println("Customer updated successfully!");
    }

    // Delete Customer
    static void deleteCustomer(int id) {

        Customer customer = findCustomer(id);

        if (customer == null) {
            System.out.println("Customer not found.");
            return;
        }

        customers.remove(customer);

        System.out.println("Customer deleted successfully!");
    }

    // Merge Customers
    static void mergeCustomer(int primaryId, int secondaryId) {

        Customer primary = findCustomer(primaryId);
        Customer secondary = findCustomer(secondaryId);

        if (primary == null || secondary == null) {
            System.out.println("One or both customers not found.");
            return;
        }

        // Merge balance
        primary.openingBalance += secondary.openingBalance;

        // Merge notes
        primary.notes = primary.notes + " | " + secondary.notes;

        // Delete secondary customer
        customers.remove(secondary);

        System.out.println("Customers merged successfully!");
        System.out.println("Primary Customer: " + primary.name);
    }

    // Display all customers
    static void displayCustomers() {

        if (customers.isEmpty()) {
            System.out.println("No customers available.");
            return;
        }

        System.out.println("\n===== CUSTOMER LIST =====");

        for (Customer customer : customers) {
            System.out.println(customer);
        }
    }

    // Export CSV
    static void exportCSV(String fileName) {

        try {
            FileWriter writer = new FileWriter(fileName);

            writer.write("CustomerID,Name,Mobile,WhatsApp,Email,Address,Notes,CreditLimit,OpeningBalance\n");

            for (Customer c : customers) {

                writer.write(
                        c.customerId + "," +
                        c.name + "," +
                        c.mobile + "," +
                        c.whatsappNumber + "," +
                        c.email + "," +
                        c.address + "," +
                        c.notes + "," +
                        c.creditLimit + "," +
                        c.openingBalance + "\n"
                );
            }

            writer.close();

            System.out.println("Customers exported to CSV successfully!");

        } catch (IOException e) {
            System.out.println("Error while exporting CSV.");
        }
    }

    // Import CSV
    static void importCSV(String fileName) {

        try {

            BufferedReader reader =
                    new BufferedReader(new FileReader(fileName));

            String line;

            // Skip header
            reader.readLine();

            while ((line = reader.readLine()) != null) {

                String[] data = line.split(",");

                if (data.length >= 9) {

                    Customer customer = new Customer(
                            Integer.parseInt(data[0]),
                            data[1],
                            data[2],
                            data[3],
                            data[4],
                            data[5],
                            data[6],
                            Double.parseDouble(data[7]),
                            Double.parseDouble(data[8])
                    );

                    customers.add(customer);

                    if (customer.customerId >= nextId) {
                        nextId = customer.customerId + 1;
                    }
                }
            }

            reader.close();

            System.out.println("Customers imported successfully!");

        } catch (IOException e) {

            System.out.println("Error while importing CSV.");

        } catch (Exception e) {

            System.out.println("Invalid CSV data.");
        }
    }

    // Main
    public static void main(String[] args) {

        // Add customers
        addCustomer(
                "Rahul Sharma",
                "9876543210",
                "9876543210",
                "rahul@gmail.com",
                "Pune",
                "Regular customer",
                50000,
                10000
        );

        addCustomer(
                "Priya Patil",
                "9876501234",
                "9876501234",
                "priya@gmail.com",
                "Mumbai",
                "Wholesale customer",
                100000,
                25000
        );

        // Display customers
        displayCustomers();

        // Update customer
        updateCustomer(
                1,
                "Rahul Sharma",
                "9999999999",
                "9999999999",
                "rahulsharma@gmail.com",
                "Pune, Maharashtra",
                "Updated customer information",
                60000,
                12000
        );

        // Display after update
        displayCustomers();

        // Merge customer 2 into customer 1
        mergeCustomer(1, 2);

        displayCustomers();

        // Export
        exportCSV("customers.csv");

        // Delete customer
        deleteCustomer(1);

        displayCustomers();
    }
}