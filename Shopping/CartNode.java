package Shopping;

class CartNode {
    Product productItem;
    int quantity;
    CartNode next;

    public CartNode(Product product, int quantity) {
        this.productItem = product;
        this.quantity = quantity;
        this.next = null;
    }
}