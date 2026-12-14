package service;

import java.util.ArrayList;
import model.Admin;
import model.Booking;
import model.Customer;
import model.Field;
import model.TimeSlot;
import model.User;
import payment.PaymentMethod;

public class BookingService {
    private ArrayList<User> users;
    private ArrayList<Field> fields;
    private ArrayList<Booking> bookings;
    private int fieldCounter;

    public BookingService() {
        this.users = new ArrayList<User>();
        this.fields = new ArrayList<Field>();
        this.bookings = new ArrayList<Booking>();
        this.fieldCounter = 1;
        initDummyData();
    }

    private void initDummyData() {
        users.add(new Admin("ADM-1", "Budi Santoso", "admin", "admin123", "Venue Manager"));
        users.add(new Customer("CST-1", "Raka Pratama", "raka", "raka123", "081234567890"));

        addField("Arena A (Outdoor)", "Rumput Sintetis", 250000);
        addField("Arena B (Indoor)", "Vinyl Pro", 300000);
    }

    public User login(String username, String password) {
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            if (u.login(username, password)) {
                return u;
            }
        }
        return null;
    }

    public Customer registerCustomer(String name, String username, String password, String phone) {
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getUsername().equalsIgnoreCase(username)) {
                return null; // Username sudah dipakai
            }
        }
        String newId = "CST-" + (users.size() + 1);
        Customer newCustomer = new Customer(newId, name, username, password, phone);
        users.add(newCustomer);
        return newCustomer;
    }

    public void addField(String name, String surface, double baseRate) {
        String newId = "FLD-" + fieldCounter;
        fieldCounter++;
        Field field = new Field(newId, name, surface, baseRate);
        fields.add(field);
    }

    public boolean updateFieldStatus(String fieldId, boolean available) {
        Field field = findFieldById(fieldId);
        if (field == null) {
            return false;
        }
        field.setAvailable(available);
        return true;
    }

    public boolean hasActiveBooking(String fieldId) {
        for (int i = 0; i < bookings.size(); i++) {
            Booking b = bookings.get(i);
            if (b.getStatus().equals("PAID")
                    && b.getField().getFieldId().equalsIgnoreCase(fieldId)) {
                return true;
            }
        }
        return false;
    }

    public boolean deleteField(String fieldId) {
        if (hasActiveBooking(fieldId)) {
            return false; // Tidak bisa dihapus jika masih ada booking aktif
        }
        for (int i = 0; i < fields.size(); i++) {
            if (fields.get(i).getFieldId().equalsIgnoreCase(fieldId)) {
                fields.remove(i);
                return true;
            }
        }
        return false;
    }

    public Field findFieldById(String fieldId) {
        for (int i = 0; i < fields.size(); i++) {
            Field f = fields.get(i);
            if (f.getFieldId().equalsIgnoreCase(fieldId)) {
                return f;
            }
        }
        return null;
    }

    public Booking findBookingById(String bookingId) {
        for (int i = 0; i < bookings.size(); i++) {
            Booking b = bookings.get(i);
            if (b.getBookingId().equalsIgnoreCase(bookingId)) {
                return b;
            }
        }
        return null;
    }

    public ArrayList<Field> getFields() {
        return fields;
    }

    public ArrayList<Booking> getBookings() {
        return bookings;
    }

    public ArrayList<Booking> getBookingsByCustomer(Customer customer) {
        ArrayList<Booking> result = new ArrayList<Booking>();
        for (int i = 0; i < bookings.size(); i++) {
            Booking b = bookings.get(i);
            if (b.getCustomer().getUserId().equals(customer.getUserId())) {
                result.add(b);
            }
        }
        return result;
    }

    public boolean isSlotAvailable(String fieldId, TimeSlot requestedSlot) {
        for (int i = 0; i < bookings.size(); i++) {
            Booking b = bookings.get(i);
            if (b.getStatus().equals("PAID")
                    && b.getField().getFieldId().equalsIgnoreCase(fieldId)
                    && b.getTimeSlot().isOverlapping(requestedSlot)) {
                return false;
            }
        }
        return true;
    }

    public Booking createBooking(Customer customer, Field field, String date, int startHour, int durationHours, PaymentMethod payment) {
        TimeSlot checkSlot = new TimeSlot(date, startHour, durationHours);
        if (!field.isAvailable() || !checkSlot.isValid() || !isSlotAvailable(field.getFieldId(), checkSlot)) {
            return null;
        }

        String bookingId = "BK-" + (bookings.size() + 1);
        Booking booking = new Booking(bookingId, customer, field, date, startHour, durationHours);

        boolean paid = booking.pay(payment);
        if (paid) {
            bookings.add(booking);
            return booking;
        }
        return null;
    }

    public double cancelBooking(String bookingId, int hoursBeforeMatch) {
        Booking booking = findBookingById(bookingId);
        if (booking == null) {
            return -1;
        }
        return booking.cancel(hoursBeforeMatch);
    }

    public double calculateTotalRevenue() {
        double total = 0;
        for (int i = 0; i < bookings.size(); i++) {
            Booking b = bookings.get(i);
            if (b.getStatus().equals("PAID")) {
                total += b.getTotalAmount();
            }
        }
        return total;
    }
}
