package business;

import data.OrderDAO;
import data.OrderItemDAO;
import data.ProductDAO;
import data.CustomerDAO;
import data.StaffDAO;
import model.Order;
import model.OrderItem;
import model.Product;
import model.Customer;
import model.Staff;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;

public class OrderService {
    private final OrderDAO orderDAO = new OrderDAO();
    private final OrderItemDAO orderItemDAO = new OrderItemDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final StaffDAO staffDAO = new StaffDAO();

    public List<Order> getAllOrders() {
        return orderDAO.findAll();
    }

    public Order getOrderById(int orderId) {
        return orderDAO.findById(orderId);
    }

    public List<Order> getOrdersByCustomer(int customerId) {
        return orderDAO.findByCustomerId(customerId);
    }

    public List<Order> getOrdersByStaff(int staffId) {
        return orderDAO.findByStaffId(staffId);
    }

    public List<Order> getOrdersByAssignedSalesman(int salesmanId) {
        return orderDAO.findByAssignedSalesmanId(salesmanId);
    }

    public List<Order> getOrdersByDateRange(Timestamp startDate, Timestamp endDate) {
        return orderDAO.findByDateRange(startDate, endDate);
    }

    public List<Order> getOrdersByStatus(String status) {
        return orderDAO.findByStatus(status);
    }

    public List<OrderItem> getOrderItems(int orderId) {
        return orderItemDAO.findByOrderId(orderId);
    }

    public Order getOrderWithItems(int orderId) {
        Order order = orderDAO.findById(orderId);
        if (order != null) {
            order.setItems(orderItemDAO.findByOrderId(orderId));
        }
        return order;
    }

    public boolean createOrder(Order order, List<OrderItem> items) {
        if (order == null || items == null || items.isEmpty()) return false;
        BigDecimal calculatedTotal = BigDecimal.ZERO;
        for (OrderItem item : items) {
            if (item == null || item.getUnitPrice() == null || item.getQuantity() <= 0) return false;
            item.calculateSubtotal();
            calculatedTotal = calculatedTotal.add(item.getSubtotal());
        }
        order.setTotalAmount(calculatedTotal);
        if (!validateOrder(order) || items == null || items.isEmpty()) {
            return false;
        }
        for (OrderItem item : items) {
            if (!validateOrderItem(item)) {
                return false;
            }
            Product product = productDAO.findById(item.getProductId());
            if (product == null || !product.getIsAvailable()) {
                return false;
            }
            if (product.getStockQuantity() < item.getQuantity()) {
                return false;
            }
        }
        return orderDAO.createOrderWithItems(order, items);
    }

    public boolean updateOrderStatus(int orderId, String status) {
        if (status == null || status.trim().isEmpty()) {
            return false;
        }
        String[] validStatuses = {"pending", "confirmed", "preparing", "ready", "delivered", "cancelled"};
        boolean valid = false;
        for (String s : validStatuses) {
            if (s.equals(status)) {
                valid = true;
                break;
            }
        }
        if (!valid) {
            return false;
        }
        Order order = orderDAO.findById(orderId);
        if (order == null) {
            return false;
        }
        if ("cancelled".equals(status) && !"cancelled".equals(order.getOrderStatus())) {
            List<OrderItem> items = orderItemDAO.findByOrderId(orderId);
            for (OrderItem item : items) {
                Product product = productDAO.findById(item.getProductId());
                if (product != null) {
                    productDAO.updateStock(product.getProductId(), product.getStockQuantity() + item.getQuantity());
                }
            }
        }
        return orderDAO.updateStatus(orderId, status);
    }

    public boolean assignSalesman(int orderId, int salesmanId) {
        Staff salesman = staffDAO.findById(salesmanId);
        if (salesman == null || !salesman.getIsActive() || !"salesman".equals(salesman.getRole())) {
            return false;
        }
        Order order = orderDAO.findById(orderId);
        if (order == null) {
            return false;
        }
        return orderDAO.updateAssignedSalesman(orderId, salesmanId);
    }

    public int createOrderWithItems(Order order) {
        return createOrder(order, order.getOrderItems()) ? order.getOrderId() : -1;
    }
    public boolean updateOrderWithItems(Order order) {
        if (order == null || order.getOrderId() <= 0 || order.getOrderItems() == null || order.getOrderItems().isEmpty()) return false;
        BigDecimal total = BigDecimal.ZERO;
        for (OrderItem item : order.getOrderItems()) {
            if (!validateOrderItem(item)) return false;
            item.calculateSubtotal();
            total = total.add(item.getSubtotal());
        }
        if (!orderDAO.updateOrderDetails(order.getOrderId(), order.getCustomerId(), order.getOrderStatus(), total)) return false;
        orderItemDAO.deleteByOrderId(order.getOrderId());
        for (OrderItem item : order.getOrderItems()) { item.setOrderId(order.getOrderId()); if (!orderItemDAO.insert(item)) return false; }
        return true;
    }
    public boolean deleteOrder(int orderId) { return updateOrderStatus(orderId, "cancelled"); }

    private boolean validateOrder(Order order) {
        if (order == null) {
            return false;
        }
        if (order.getCustomerId() <= 0) {
            return false;
        }
        Customer customer = customerDAO.findById(order.getCustomerId());
        if (customer == null || !customer.getIsActive()) {
            return false;
        }
        if (order.getOrderDate() == null) {
            return false;
        }
        if (order.getTotalAmount() == null || order.getTotalAmount().compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        if (order.getOrderStatus() == null || order.getOrderStatus().trim().isEmpty()) {
            return false;
        }
        return true;
    }

    private boolean validateOrderItem(OrderItem item) {
        if (item == null) {
            return false;
        }
        if (item.getProductId() <= 0) {
            return false;
        }
        if (item.getQuantity() <= 0) {
            return false;
        }
        if (item.getUnitPrice() == null || item.getUnitPrice().compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        return true;
    }
}