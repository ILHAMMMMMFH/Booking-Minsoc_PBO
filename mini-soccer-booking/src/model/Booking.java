package model;

import payment.PaymentMethod;

public class Booking implements Cancelable {
    private String bookingId;
    private Customer customer;
    private Field field;
    private TimeSlot timeSlot; // Composition
    private String paymentMethodName;
    private String status; // PENDING, PAID, CANCELLED
    private double totalAmount;

    public Booking(String bookingId, Customer customer, Field field, String date, int startHour, int durationHours) {
        this.bookingId = bookingId;
        this.customer = customer;
        this.field = field;
        // Composition: TimeSlot dibuat langsung di dalam Booking
        this.timeSlot = new TimeSlot(date, startHour, durationHours);
        this.totalAmount = field.calculateCost(this.timeSlot);
        this.status = "PENDING";
        this.paymentMethodName = "-";
    }

    public String getBookingId() {
        return bookingId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Field getField() {
        return field;
    }

    public TimeSlot getTimeSlot() {
        return timeSlot;
    }

    public String getPaymentMethodName() {
        return paymentMethodName;
    }

    public String getStatus() {
        return status;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    // Dependency ke PaymentMethod (Strategy Pattern)
    public boolean pay(PaymentMethod payment) {
        if (payment == null) {
            return false;
        }
        boolean success = payment.processPayment(totalAmount);
        if (success) {
            this.paymentMethodName = payment.getMethodName();
            this.status = "PAID";
        }
        return success;
    }

    @Override
    public boolean canBeCancelled(int hoursBeforeMatch) {
        return status.equals("PAID") && hoursBeforeMatch >= 6;
    }

    @Override
    public double calculateRefundAmount(int hoursBeforeMatch) {
        if (!canBeCancelled(hoursBeforeMatch)) {
            return 0;
        }
        if (hoursBeforeMatch >= 24) {
            return totalAmount; // Refund 100%
        } else {
            return totalAmount * 0.5; // Refund 50%
        }
    }

    public double cancel(int hoursBeforeMatch) {
        if (canBeCancelled(hoursBeforeMatch)) {
            double refund = calculateRefundAmount(hoursBeforeMatch);
            this.status = "CANCELLED";
            return refund;
        }
        return -1; // Gagal dibatalkan
    }
}
