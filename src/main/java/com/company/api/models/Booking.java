package com.company.api.models;

/** POJO serialised to JSON by Jackson (restful-booker /booking payload). */
public class Booking {
    public String firstname;
    public String lastname;
    public int totalprice;
    public boolean depositpaid;
    public BookingDates bookingdates;
    public String additionalneeds;

    public Booking() {}

    public Booking(String firstname, String lastname, int totalprice, String checkin, String checkout) {
        this.firstname = firstname;
        this.lastname = lastname;
        this.totalprice = totalprice;
        this.depositpaid = true;
        this.bookingdates = new BookingDates(checkin, checkout);
        this.additionalneeds = "Breakfast";
    }

    public static class BookingDates {
        public String checkin;
        public String checkout;

        public BookingDates() {}

        public BookingDates(String checkin, String checkout) {
            this.checkin = checkin;
            this.checkout = checkout;
        }
    }
}
