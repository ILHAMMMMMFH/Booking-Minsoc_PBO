package payment;

public class BankTransferPayment implements PaymentMethod {
    private String bankName;
    private String virtualAccountNumber;

    public BankTransferPayment(String bankName, String virtualAccountNumber) {
        this.bankName = bankName;
        this.virtualAccountNumber = virtualAccountNumber;
    }

    @Override
    public boolean processPayment(double amount) {
        if (amount <= 0) {
            return false;
        }
        System.out.println("\n[TRANSFER BANK] Bank : " + bankName);
        System.out.println("[TRANSFER BANK] VA   : " + virtualAccountNumber);
        System.out.println("[TRANSFER BANK] Total: Rp " + (long) amount);
        System.out.println("[TRANSFER BANK] Status: BERHASIL");
        return true;
    }

    @Override
    public String getMethodName() {
        return "Transfer " + bankName + " (VA " + virtualAccountNumber + ")";
    }
}
