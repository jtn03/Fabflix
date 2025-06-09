package movies;

import java.util.ArrayList;

public class ShoppingCart {
    private ArrayList<Movie> cart;

    public ShoppingCart() {
        cart = new ArrayList<>();
    }

    public void addMovie(Movie movie) {
        for (Movie m : cart) {
            if (m.getId().equals(movie.getId())) {
                m.modifyQuantity(1);
                return;
            }
        }
        cart.add(movie);
    }

    public boolean removeMovie(String id) {
        for (Movie m : cart) {
            if (m.getId().equals(id)) {
                cart.remove(m);
                return true;
            }
        }
        return false;
    }

    public int getCount() {
        return cart.size();
    }

    public int getTotalPrice() {
        int total = 0;
        for (Movie m: cart) {
            total += (m.getPrice() * m.getQuantity());
        }
        return total;
    }

    public Movie getMovie(int index) {
        return cart.get(index);
    }

    public Movie getMoviebyID(String id) {
        for (Movie m : cart) {
            if (m.getId().equals(id)) {
                return m;
            }
        }
        return null;
    }

    public void emptyCart() {
        cart.clear();
    }

}

