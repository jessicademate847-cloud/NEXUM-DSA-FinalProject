package NEXUM;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Passenger {
    private final String ticketNumber;
    private final Destination destination;
    private final PassengerType type;
    private final double baseFare;
    private final double finalFare;
    private int jeepneyNumber;
    private int seatNumber;
    private final LocalDateTime timeIssued;

    public Passenger(String ticketNumber, Destination destination, PassengerType type, int jeepneyNumber, int seatNumber) {
        this.ticketNumber = ticketNumber;
        this.destination = destination;
        this.type = type;
        this.baseFare = destination.getBaseFare();
        this.finalFare = this.baseFare * (1.0 - type.getDiscountRate());
        this.jeepneyNumber = jeepneyNumber;
        this.seatNumber = seatNumber;
        this.timeIssued = LocalDateTime.now();
    }

    public String getTicketNumber() {
        return ticketNumber;
    }

    public Destination getDestination() {
        return destination;
    }

    public PassengerType getType() {
        return type;
    }

    public double getBaseFare() {
        return baseFare;
    }

    public double getFinalFare() {
        return finalFare;
    }

    public int getJeepneyNumber() {
        return jeepneyNumber;
    }

    public void setJeepneyNumber(int jeepneyNumber) {
        this.jeepneyNumber = jeepneyNumber;
    }

    public int getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(int seatNumber) {
        this.seatNumber = seatNumber;
    }

    public LocalDateTime getTimeIssued() {
        return timeIssued;
    }

    public String getFormattedTicket() {
        DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("MMM dd, yyyy");
        DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("hh:mm:ss a");
        LocalDateTime expiresAt = timeIssued.plusMinutes(20);

        StringBuilder sb = new StringBuilder();
        sb.append("=========================================\n");
        sb.append("            NEXUM  |  SAKAYSYNC          \n");
        sb.append("     BOAC JEEPNEY TERMINAL BOARDING PASS \n");
        sb.append("=========================================\n");
        sb.append("Ticket No.   : ").append(ticketNumber).append("\n");
        sb.append("Route        : Boac -> ").append(destination.getName()).append("\n");
        sb.append("Category     : ").append(type.getLabel()).append("\n");
        sb.append("Jeepney No.  : Jeepney ").append(jeepneyNumber).append("\n");
        sb.append("Seat No.     : Seat ").append(seatNumber).append(" (of 22)\n");
        sb.append("-----------------------------------------\n");
        sb.append("Base Fare    : ₱").append(String.format("%.2f", baseFare)).append("\n");
        if (type.getDiscountRate() > 0) {
            sb.append("Discount     : 20% OFF\n");
        }
        sb.append("Total Fare   : ₱").append(String.format("%.2f", finalFare)).append("\n");
        sb.append("-----------------------------------------\n");
        sb.append("Date Issued  : ").append(timeIssued.format(dateFmt)).append("\n");
        sb.append("Time Issued  : ").append(timeIssued.format(timeFmt)).append("\n");
        sb.append("Valid Until  : ").append(expiresAt.format(timeFmt)).append(" (20 mins)\n");
        sb.append("=========================================\n");
        sb.append("REMINDERS:\n");
        sb.append("• Valid for 20 minutes only.\n");
        sb.append("• If your assigned seat reaches 22,\n");
        sb.append("  proceed to the terminal.\n");
        if (type.getDiscountRate() > 0) {
            sb.append("• Bring and present your ID to claim\n");
            sb.append("  your 20% discount.\n");
        }
        sb.append("=========================================\n");
        sb.append(" \"Connect with the best, we handle the rest\"\n");
        return sb.toString();
    }
}
