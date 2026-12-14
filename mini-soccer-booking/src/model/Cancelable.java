package model;

public interface Cancelable {
    boolean canBeCancelled(int hoursBeforeMatch);
    double calculateRefundAmount(int hoursBeforeMatch);
}
 