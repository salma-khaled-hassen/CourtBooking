public class TennisCourt extends Court {
    private static final double RACKET_FEE = 20;
    public TennisCourt(int id, String name, double pricePerHour) {
        super(id, name, pricePerHour);
    }
    @Override public String getType() { return "Tennis"; }
    @Override public double calculatePrice(double hours) {
        return hours * getPricePerHour() + RACKET_FEE;
    }
}
