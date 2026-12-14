package model;

public class Customer extends User {
    private String phoneNumber;

    public Customer(String userId, String name, String username, String password, String phoneNumber) {
        super(userId, name, username, password);
        this.phoneNumber = phoneNumber;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    @Override
    public String getRoleLabel() {
        return "CUSTOMER";
    }

    @Override
    public void displayDashboardHeader() {
        System.out.println("\n==========================================");
        System.out.println("DASHBOARD " + getRoleLabel() + " - " + getName() + " (" + phoneNumber + ")");
        System.out.println("==========================================");
    }
}
