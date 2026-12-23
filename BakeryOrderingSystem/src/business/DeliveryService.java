package business;

import data.DeliveryDAO;
import data.OrderDAO;
import data.CustomerDAO;
import data.StaffDAO;
import model.Delivery;
import model.Order;
import model.Customer;
import model.Staff;
import java.sql.Timestamp;
import java.util.List;

public class DeliveryService {
    private final DeliveryDAO deliveryDAO = new DeliveryDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final StaffDAO staffDAO = new StaffDAO();

    public List<Delivery> getAllDeliveries() {
        return deliveryDAO.findAll();
    }

    public Delivery getDeliveryById(int deliveryId) {
        return deliveryDAO.findById(deliveryId);
    }

    public Delivery getDeliveryByOrderId(int orderId) {
        return deliveryDAO.findByOrderId(orderId);
    }

    public List<Delivery> getDeliveriesByCustomer(int customerId) {
        return deliveryDAO.findByCustomerId(customerId);
    }

    public List<Delivery> getDeliveriesByAssignedStaff(int staffId) {
        return deliveryDAO.findByAssignedStaffId(staffId);
    }

    public List<Delivery> getDeliveriesByStatus(String status) {
        return deliveryDAO.findByStatus(status);
    }

    public List<Delivery> getDeliveriesByDateRange(Timestamp startDate, Timestamp endDate) {
        return deliveryDAO.findByDateRange(startDate, endDate);
    }

    public boolean createDelivery(Delivery delivery) {
        if (!validateDelivery(delivery)) {
            return false;
        }

        Order order = orderDAO.findById(delivery.getOrderId());
        if (order == null) {
            return false;
        }

        Customer customer = customerDAO.findById(delivery.getCustomerId());
        if (customer == null || !customer.getIsActive()) {
            return false;
        }

        if (delivery.getAssignedStaffId() != null) {
            Staff staff = staffDAO.findById(delivery.getAssignedStaffId());
            if (staff == null || !staff.getIsActive()) {
                return false;
            }
        }

        return deliveryDAO.insert(delivery);
    }

    public boolean updateDelivery(Delivery delivery) {
        if (!validateDelivery(delivery)) {
            return false;
        }
        Delivery existing = deliveryDAO.findById(delivery.getDeliveryId());
        if (existing == null) {
            return false;
        }
        return deliveryDAO.update(delivery);
    }

    public boolean updateDeliveryStatus(int deliveryId, String status) {
        if (status == null || status.trim().isEmpty()) {
            return false;
        }
        String[] validStatuses = {"pending", "assigned", "in_transit", "out_for_delivery", "delivered", "failed"};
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
        Delivery delivery = deliveryDAO.findById(deliveryId);
        if (delivery == null) {
            return false;
        }
        delivery.setDeliveryStatus(status);
        return deliveryDAO.update(delivery);
    }

    public boolean assignStaff(int deliveryId, int staffId) {
        Staff staff = staffDAO.findById(staffId);
        if (staff == null || !staff.getIsActive()) {
            return false;
        }
        Delivery delivery = deliveryDAO.findById(deliveryId);
        if (delivery == null) {
            return false;
        }
        delivery.setAssignedStaffId(staffId);
        return deliveryDAO.update(delivery);
    }

    public boolean addDelivery(Delivery delivery) { return createDelivery(delivery); }
    public boolean deleteDelivery(int deliveryId) { return deliveryDAO.delete(deliveryId); }

    private boolean validateDelivery(Delivery delivery) {
        if (delivery == null) {
            return false;
        }
        if (delivery.getOrderId() <= 0) {
            return false;
        }
        if (delivery.getCustomerId() <= 0) {
            return false;
        }
        if (delivery.getDeliveryAddress() == null || delivery.getDeliveryAddress().trim().isEmpty()) {
            return false;
        }
        if (delivery.getPhoneNumber() == null || delivery.getPhoneNumber().trim().isEmpty()) {
            return false;
        }
        if (delivery.getDeliveryStatus() == null || delivery.getDeliveryStatus().trim().isEmpty()) {
            return false;
        }
        if (delivery.getDeliveryDate() == null) {
            return false;
        }
        return true;
    }
}