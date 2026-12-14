package payment;

public class QrisPayment implements PaymentMethod {
    private String merchantId;

    public QrisPayment(String merchantId) {
        this.merchantId = merchantId;
    }

    @Override
    public boolean processPayment(double amount) {
        if (amount <= 0) {
            return false;
        }
        System.out.println("\n[QRIS] Merchant ID : " + merchantId);
        System.out.println("[QRIS] Nominal     : Rp " + (long) amount);
        System.out.println("[QRIS] Status      : BERHASIL");
        return true;
    }

    @Override
    public String getMethodName() {
        return "QRIS (" + merchantId + ")";
    }
}
