public class OrderItem {
    menu menuItem;
    int quantity;

    OrderItem(menu menu, int qty) {
        this.menuItem = menu;
        this.quantity = qty;
    }

    int total() {
        return (menuItem == null) ? 0 : menuItem.harga * quantity;
    }
}
