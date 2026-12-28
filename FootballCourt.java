public class FootballCourt extends Court {
    public FootballCourt(int id, String name, double pricePerHour) {
        super(id, name, pricePerHour);
    }
    @Override public String getType() { return "Football"; }
    @Override public double calculatePrice(double hours) {
        return hours * getPricePerHour();
    }
}
