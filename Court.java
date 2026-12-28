public abstract class Court {
    private int id;
    private String name;
    private double pricePerHour;

    protected Court(int id, String name, double pricePerHour) {
        this.id = id;
        setName(name);
        setPricePerHour(pricePerHour);
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public double getPricePerHour() { return pricePerHour; }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty())
            throw new IllegalArgumentException("Court name is required");
        this.name = name.trim().replace("|", "-");
    }

    public void setPricePerHour(double price) {
        if (price <= 0) throw new IllegalArgumentException("Price must be greater than zero");
        this.pricePerHour = price;
    }

    /** Each court type provides its own type name (abstract method) */
    public abstract String getType();

    /** Each court type calculates its price its own way (polymorphism) */
    public abstract double calculatePrice(double hours);

    /** Factory: creates the right court subclass for the given type */
    public static Court create(String type, int id, String name, double price) {
        switch (type) {
            case "Football": return new FootballCourt(id, name, price);
            case "Padel":    return new PadelCourt(id, name, price);
            case "Tennis":   return new TennisCourt(id, name, price);
            default: throw new IllegalArgumentException("Unknown court type: " + type);
        }
    }

    public static final String[] TYPES = {"Football", "Padel", "Tennis"};

    @Override
    public String toString() { return name + " (" + getType() + ")"; }
}
