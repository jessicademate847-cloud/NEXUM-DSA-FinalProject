package NEXUM;

public enum Destination {
    SANTA_CRUZ("Santa Cruz", "S", 70.0),
    GASAN("Gasan", "G", 40.0),
    BUENAVISTA("Buenavista", "B", 60.0),
    TORRIJOS("Torrijos", "T", 140.0),
    MOGPOG("Mogpog", "M", 20.0);

    private final String name;
    private final String prefix;
    private final double baseFare;

    Destination(String name, String prefix, double baseFare) {
        this.name = name;
        this.prefix = prefix;
        this.baseFare = baseFare;
    }

    public String getName() {
        return name;
    }

    public String getPrefix() {
        return prefix;
    }

    public double getBaseFare() {
        return baseFare;
    }

    @Override
    public String toString() {
        return name + " (₱" + String.format("%.2f", baseFare) + ")";
    }
}
