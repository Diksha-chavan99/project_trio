import java.util.*;

public class RBACSystem {

    // Roles
    enum Role {
        OWNER,
        MANAGER,
        STAFF
    }

    // Permissions
    enum Permission {
        CUSTOMER,
        LEDGER,
        REPORTS,
        SETTINGS,
        INVENTORY,
        PAYMENTS,
        INVITE_USER,
        REMOVE_USER,
        CHANGE_ROLE
    }

    // User class
    static class User {
        int id;
        String name;
        String email;
        Role role;

        User(int id, String name, String email, Role role) {
            this.id = id;
            this.name = name;
            this.email = email;
            this.role = role;
        }

        @Override
        public String toString() {
            return "ID: " + id +
                    ", Name: " + name +
                    ", Email: " + email +
                    ", Role: " + role;
        }
    }

    // Permission Matrix
    static Map<Role, Set<Permission>> permissionMatrix = new HashMap<>();

    // List of users
    static List<User> users = new ArrayList<>();

    // Initialize permission matrix
    static void initializePermissions() {

        permissionMatrix.put(Role.OWNER, EnumSet.of(
                Permission.CUSTOMER,
                Permission.LEDGER,
                Permission.REPORTS,
                Permission.SETTINGS,
                Permission.INVENTORY,
                Permission.PAYMENTS,
                Permission.INVITE_USER,
                Permission.REMOVE_USER,
                Permission.CHANGE_ROLE
        ));

        permissionMatrix.put(Role.MANAGER, EnumSet.of(
                Permission.CUSTOMER,
                Permission.LEDGER,
                Permission.REPORTS,
                Permission.INVENTORY,
                Permission.PAYMENTS,
                Permission.INVITE_USER
        ));

        permissionMatrix.put(Role.STAFF, EnumSet.of(
                Permission.CUSTOMER,
                Permission.INVENTORY
        ));
    }

    // Check permission
    static boolean hasPermission(Role role, Permission permission) {
        return permissionMatrix.get(role).contains(permission);
    }

    // Invite user
    static void inviteUser(User currentUser, String name,
                           String email, Role role) {

        if (!hasPermission(currentUser.role, Permission.INVITE_USER)) {
            System.out.println("Access Denied: You cannot invite users.");
            return;
        }

        int newId = users.size() + 1;

        User newUser = new User(newId, name, email, role);
        users.add(newUser);

        System.out.println("User invited successfully!");
        System.out.println(newUser);
    }

    // Remove user
    static void removeUser(User currentUser, int userId) {

        if (!hasPermission(currentUser.role, Permission.REMOVE_USER)) {
            System.out.println("Access Denied: You cannot remove users.");
            return;
        }

        for (User user : users) {

            if (user.id == userId) {
                users.remove(user);
                System.out.println("User removed successfully!");
                return;
            }
        }

        System.out.println("User not found.");
    }

    // Change role
    static void changeRole(User currentUser, int userId, Role newRole) {

        if (!hasPermission(currentUser.role, Permission.CHANGE_ROLE)) {
            System.out.println("Access Denied: You cannot change roles.");
            return;
        }

        for (User user : users) {

            if (user.id == userId) {
                user.role = newRole;

                System.out.println(
                        "Role changed successfully to " + newRole
                );

                return;
            }
        }

        System.out.println("User not found.");
    }

    // Display all users
    static void displayUsers() {

        System.out.println("\n----- USER LIST -----");

        for (User user : users) {
            System.out.println(user);
        }
    }

    // Display permission matrix
    static void displayPermissionMatrix() {

        System.out.println("\n----- PERMISSION MATRIX -----");

        for (Role role : Role.values()) {

            System.out.println("\nRole: " + role);

            for (Permission permission : Permission.values()) {

                if (hasPermission(role, permission)) {
                    System.out.println(permission + " : ALLOWED");
                } else {
                    System.out.println(permission + " : DENIED");
                }
            }
        }
    }

    // Main method
    public static void main(String[] args) {

        initializePermissions();

        // Create Owner
        User owner = new User(
                1,
                "Diksha",
                "diksha@gmail.com",
                Role.OWNER
        );

        users.add(owner);

        // Owner invites Manager
        inviteUser(
                owner,
                "Rahul",
                "rahul@gmail.com",
                Role.MANAGER
        );

        // Owner invites Staff
        inviteUser(
                owner,
                "Priya",
                "priya@gmail.com",
                Role.STAFF
        );

        displayUsers();

        // Display Permission Matrix
        displayPermissionMatrix();

        // Find Manager
        User manager = users.get(1);

        // Manager tries to invite another user
        inviteUser(
                manager,
                "Amit",
                "amit@gmail.com",
                Role.STAFF
        );

        // Manager tries to remove user
        removeUser(manager, 3);

        // Owner changes Staff role to Manager
        changeRole(owner, 3, Role.MANAGER);

        displayUsers();

        // Test permissions
        System.out.println("\n----- PERMISSION TEST -----");

        System.out.println(
                "Owner can change role: " +
                hasPermission(Role.OWNER, Permission.CHANGE_ROLE)
        );

        System.out.println(
                "Manager can change role: " +
                hasPermission(Role.MANAGER, Permission.CHANGE_ROLE)
        );

        System.out.println(
                "Staff can access inventory: " +
                hasPermission(Role.STAFF, Permission.INVENTORY)
        );

        System.out.println(
                "Staff can access payments: " +
                hasPermission(Role.STAFF, Permission.PAYMENTS)
        );
    }
}