package NEXUM;

public enum PassengerType {
    REGULAR("Regular", 0.0),
    STUDENT("Student", 0.20),
    SENIOR("Senior Citizen", 0.20),
    PWD("PWD", 0.20),
    PREGNANT("Pregnant", 0.20);

    private final String label;
    private final double discountRate;

    PassengerType(String label, double discountRate) {
        this.label = label;
        this.discountRate = discountRate;
    }

    public String getLabel() {
        return label;
    }

    public double getDiscountRate() {
        return discountRate;
    }

    @Override
    public String toString() {
        return label;
    }
}
