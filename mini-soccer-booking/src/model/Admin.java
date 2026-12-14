package model;

public class Admin extends User {
    private String adminLevel;

    public Admin(String userId, String name, String username, String password, String adminLevel) {
        super(userId, name, username, password);
        this.adminLevel = adminLevel;
    }

    public String getAdminLevel() {
        return adminLevel;
    }

    @Override
    public String getRoleLabel() {
        return "ADMIN";
    }

    @Override
    public void displayDashboardHeader() {
        System.out.println("\n==========================================");
        System.out.println("DASHBOARD " + getRoleLabel() + " - " + getName() + " (" + adminLevel + ")");
        System.out.println("==========================================");
    }
}
