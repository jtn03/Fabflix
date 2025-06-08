package movies;

public class Movie {
    private final String id;
    private final String title;
    private int quantity;
    private int price;

    public Movie(String id, String title, int quantity, int price) {
        this.id = id;
        this.title = title;
        this.quantity = quantity;
        this.price = price;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public void modifyQuantity(int quantity) {
        this.quantity += quantity;
    }

    public int getTotalPrice() { return price * quantity; }
}

