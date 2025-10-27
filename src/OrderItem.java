public class OrderItem {
    Menu menuItem;
    int quantity;

    OrderItem(Menu menu, int qty) {
        this.menuItem = menu;
        this.quantity = qty;
    }

    int total() {
        return (menuItem == null) ? 0 : menuItem.harga * quantity;
    }
}
