package business;

import data.SalesDAO;
import data.OrderDAO;
import data.CustomerDAO;
import data.StaffDAO;
import model.Sales;
import model.Order;
import model.Customer;
import model.Staff;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;

public class SalesService {
    private final SalesDAO salesDAO = new SalesDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final StaffDAO staffDAO = new StaffDAO();

    public List<Sales> getAllSales() {
        return salesDAO.findAll();
    }

    public Sales getSaleById(int saleId) {
        return salesDAO.findById(saleId);
    }

    public Sales getSaleByOrderId(int orderId) {
        return salesDAO.findByOrderId(orderId);
    }

    public List<Sales> getSalesByCustomer(int customerId) {
        return salesDAO.findByCustomerId(customerId);
    }

    public List<Sales> getSalesByStaff(int staffId) {
        return salesDAO.findByStaffId(staffId);
    }

    public List<Sales> getSalesByDateRange(Timestamp startDate, Timestamp endDate) {
        return salesDAO.findByDateRange(startDate, endDate);
    }

    public boolean recordSale(Sales sales) {
        if (!validateSale(sales)) {
            return false;
        }

        Order order = orderDAO.findById(sales.getOrderId());
        if (order == null) {
            return false;
        }

        Customer customer = customerDAO.findById(sales.getCustomerId());
        if (customer == null || !customer.getIsActive()) {
            return false;
        }

        Staff staff = staffDAO.findById(sales.getStaffId());
        if (staff == null || !staff.getIsActive()) {
            return false;
        }

        return salesDAO.insert(sales);
    }

    public boolean updateSale(Sales sales) {
        if (!validateSale(sales)) {
            return false;
        }
        Sales existing = salesDAO.findById(sales.getSaleId());
        if (existing == null) {
            return false;
        }
        return salesDAO.update(sales);
    }

    public BigDecimal getTotalSalesByDateRange(Timestamp startDate, Timestamp endDate) {
        List<Sales> salesList = salesDAO.findByDateRange(startDate, endDate);
        BigDecimal total = BigDecimal.ZERO;
        for (Sales sale : salesList) {
            total = total.add(sale.getTotalAmount());
        }
        return total;
    }

    public BigDecimal getTotalSalesByStaff(int staffId, Timestamp startDate, Timestamp endDate) {
        List<Sales> salesList = salesDAO.findByStaffId(staffId);
        BigDecimal total = BigDecimal.ZERO;
        for (Sales sale : salesList) {
            if (sale.getSaleDate().after(startDate) && sale.getSaleDate().before(endDate)) {
                total = total.add(sale.getTotalAmount());
            }
        }
        return total;
    }

    public List<model.OrderItem> getOrderItemsForReport(int orderId) {
        return new data.OrderItemDAO().findByOrderId(orderId);
    }

    public List<Sales> generateSalesReport(Timestamp start, Timestamp end) {
        return salesDAO.findByDateRange(start, end);
    }

    private boolean validateSale(Sales sales) {
        if (sales == null) {
            return false;
        }
        if (sales.getOrderId() <= 0) {
            return false;
        }
        if (sales.getCustomerId() <= 0) {
            return false;
        }
        if (sales.getStaffId() <= 0) {
            return false;
        }
        if (sales.getSaleDate() == null) {
            return false;
        }
        if (sales.getTotalAmount() == null || sales.getTotalAmount().compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        if (sales.getPaymentStatus() == null || sales.getPaymentStatus().trim().isEmpty()) {
            return false;
        }
        return true;
    }
}