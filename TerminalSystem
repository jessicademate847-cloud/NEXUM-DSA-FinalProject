package NEXUM;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TerminalSystem {
    private final Map<String, MyQueue<Passenger>> queues;
    private final Map<String, Integer> destinationCounters;
    private final List<Jeepney> jeepneyFleet;

    public TerminalSystem() {
        this.queues = new HashMap<>();
        this.destinationCounters = new HashMap<>();
        this.jeepneyFleet = new ArrayList<>();

        for (Destination dest : Destination.values()) {
            String prefix = dest.getPrefix();
            queues.put(prefix, new MyQueue<>());
            destinationCounters.put(prefix, 0);
            jeepneyFleet.add(new Jeepney(1, dest));
        }
    }

    public Passenger addPassenger(Destination destination, PassengerType type) {
        String prefix = destination.getPrefix();
        int nextCount = destinationCounters.get(prefix) + 1;
        destinationCounters.put(prefix, nextCount);

        String ticketNumber = String.format("%s-%03d", prefix, nextCount);
        int jeepneyNumber = ((nextCount - 1) / Jeepney.CAPACITY) + 1;
        int seatNumber = ((nextCount - 1) % Jeepney.CAPACITY) + 1;

        Passenger passenger = new Passenger(ticketNumber, destination, type, jeepneyNumber, seatNumber);
        queues.get(prefix).enqueue(passenger);
        return passenger;
    }

    public String cancelReservation(String ticketNumber) {
        if (ticketNumber == null || !ticketNumber.contains("-")) {
            return "Invalid ticket format. Please enter a ticket like S-001.";
        }

        String normalized = ticketNumber.trim().toUpperCase();
        String prefix = normalized.split("-")[0];
        MyQueue<Passenger> targetQueue = queues.get(prefix);

        if (targetQueue == null) {
            return "Unknown destination prefix in ticket: " + normalized;
        }

        Passenger removed = targetQueue.removeByTicket(normalized);
        if (removed == null) {
            return "Ticket " + normalized + " was not found in the active queue.";
        }

        return "Success! Ticket " + removed.getTicketNumber() + " (" + removed.getDestination().getName() + ") has been cancelled.";
    }

    public List<Passenger> getActiveWaitingPassengers() {
        List<Passenger> all = new ArrayList<>();
        for (Destination dest : Destination.values()) {
            MyQueue<Passenger> q = queues.get(dest.getPrefix());
            if (q != null) {
                all.addAll(q.getAllPassengers());
            }
        }
        return all;
    }

    public Map<String, MyQueue<Passenger>> getQueues() {
        return queues;
    }

    public List<Jeepney> getJeepneyFleet() {
        return jeepneyFleet;
    }
}
