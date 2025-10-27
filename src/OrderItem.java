public class OrderItem {
    Menu menuItem;
    int quantity;

    public OrderItem(Menu menu, int qty) {
        this.menuItem = menu;
        this.quantity = qty;
    }

    public int total() {
        return (menuItem == null) ? 0 : menuItem.harga * quantity;
    }
}
