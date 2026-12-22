import java.time.LocalDate;

public class SaleRecord {

    private int lineId;
    private int orderId;
    private String customerName;
    private LocalDate orderDate;
    private String productName;
    private int quantity;
    private double unitPrice;
    private String orderStatus;

    public SaleRecord(int lineId, int orderId, String customerName,
            LocalDate orderDate, String productName, int quantity,
            double unitPrice, String orderStatus) {

        this.lineId = lineId;
        this.orderId = orderId;
        this.customerName = customerName;
        this.orderDate = orderDate;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.orderStatus = orderStatus;
    }

    public int getLineId() {
        return lineId;
    }

    public int getOrderId() {
        return orderId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public LocalDate getOrderDate() {
        return orderDate;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    @Override
    public String toString() {
        return "Line ID: " + lineId
                + ", Order ID: " + orderId
                + ", Customer: " + customerName
                + ", Date: " + orderDate
                + ", Product: " + productName
                + ", Quantity: " + quantity
                + ", Unit Price: RWF " + unitPrice
                + ", Status: " + orderStatus;
    }
}
