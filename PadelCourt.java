public class PadelCourt extends Court {
    public PadelCourt(int id, String name, double pricePerHour) {
        super(id, name, pricePerHour);
    }
    @Override public String getType() { return "Padel"; }
    @Override public double calculatePrice(double hours) {
        double total = hours * getPricePerHour();
        return hours >= 2 ? total * 0.9 : total;
    }
}
