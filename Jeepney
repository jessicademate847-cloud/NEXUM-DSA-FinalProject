package NEXUM;

public class Jeepney {
    public static final int CAPACITY = 22;

    private final int jeepneyNumber;
    private final Destination destination;
    private int currentPassengerCount;

    public Jeepney(int jeepneyNumber, Destination destination) {
        this.jeepneyNumber = jeepneyNumber;
        this.destination = destination;
        this.currentPassengerCount = 0;
    }

    public int getJeepneyNumber() {
        return jeepneyNumber;
    }

    public Destination getDestination() {
        return destination;
    }

    public int getCurrentPassengerCount() {
        return currentPassengerCount;
    }

    public void incrementCount() {
        if (currentPassengerCount < CAPACITY) {
            currentPassengerCount++;
        }
    }

    public boolean isFull() {
        return currentPassengerCount >= CAPACITY;
    }
}
