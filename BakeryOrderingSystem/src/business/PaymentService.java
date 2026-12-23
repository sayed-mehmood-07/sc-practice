package business;

import data.PaymentDAO;
import data.OrderDAO;
import model.Payment;
import model.Order;
import java.math.BigDecimal;
import java.util.List;

public class PaymentService {
    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final OrderDAO orderDAO = new OrderDAO();

    public List<Payment> getAllPayments() {
        return paymentDAO.findAll();
    }

    public Payment getPaymentById(int paymentId) {
        return paymentDAO.findById(paymentId);
    }

    public Payment getPaymentByOrderId(int orderId) {
        List<Payment> payments = paymentDAO.findByOrderId(orderId);
        return payments.isEmpty() ? null : payments.get(0);
    }

    public boolean processPayment(Payment payment) {
        if (!validatePayment(payment)) {
            return false;
        }

        Order order = orderDAO.findById(payment.getOrderId());
        if (order == null) {
            return false;
        }

        // Verify payment amount matches order total amount
        if (payment.getAmount().compareTo(order.getTotalAmount()) < 0) {
            return false;
        }

        boolean success = paymentDAO.insert(payment);
        return success;
    }

    public Payment addPayment(Payment payment) {
        return processPayment(payment) ? payment : null;
    }
    public boolean deletePayment(int paymentId) { return paymentDAO.delete(paymentId); }

    public boolean updatePayment(Payment payment) {
        if (!validatePayment(payment)) {
            return false;
        }
        Payment existing = paymentDAO.findById(payment.getPaymentId());
        if (existing == null) {
            return false;
        }
        return paymentDAO.update(payment);
    }

    private boolean validatePayment(Payment payment) {
        if (payment == null) {
            return false;
        }
        if (payment.getOrderId() <= 0) {
            return false;
        }
        if (payment.getAmount() == null || payment.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        if (payment.getPaymentMethod() == null || payment.getPaymentMethod().trim().isEmpty()) {
            return false;
        }
        String method = payment.getPaymentMethod().trim().toLowerCase();
        if (!method.equals("cash") && !method.equals("card") && !method.equals("bank_transfer") && !method.equals("e_wallet")) {
            return false;
        }
        return true;
    }
}
