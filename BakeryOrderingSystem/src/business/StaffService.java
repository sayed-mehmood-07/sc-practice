package business;

import data.StaffDAO;
import model.Staff;
import java.util.List;
import java.util.regex.Pattern;

public class StaffService {
    private final StaffDAO staffDAO = new StaffDAO();

    public Staff authenticate(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            return null;
        }
        Staff staff = staffDAO.findByUsername(username.trim());
        if (staff != null && staff.getIsActive() && staff.getPasswordHash().equals(password)) {
            return staff;
        }
        return null;
    }

    public Staff getStaffById(int staffId) {
        return staffDAO.findById(staffId);
    }

    public List<Staff> getAllStaff() {
        return staffDAO.findAll();
    }

    public List<Staff> getAllStaffIncludingInactive() {
        return staffDAO.findAllIncludingInactive();
    }

    public List<Staff> getStaffByRole(String role) {
        return staffDAO.findByRole(role);
    }

    public Staff addStaff(Staff staff) {
        if (!validateStaff(staff)) {
            return null;
        }
        if (staffDAO.existsByUsername(staff.getUsername())) {
            return null;
        }
        return staffDAO.insert(staff) ? staff : null;
    }

    public boolean updateStaff(Staff staff) {
        if (!validateStaff(staff)) {
            return false;
        }
        Staff existing = staffDAO.findByUsername(staff.getUsername());
        if (existing != null && existing.getStaffId() != staff.getStaffId()) {
            return false;
        }
        return staffDAO.update(staff);
    }

    public boolean updatePassword(int staffId, String newPassword) {
        if (newPassword == null || newPassword.length() < 4) {
            return false;
        }
        return staffDAO.updatePassword(staffId, newPassword);
    }

    public boolean deactivateStaff(int staffId) {
        Staff staff = staffDAO.findById(staffId);
        if (staff == null) {
            return false;
        }
        staff.setIsActive(false);
        return staffDAO.update(staff);
    }

    public boolean activateStaff(int staffId) {
        Staff staff = staffDAO.findById(staffId);
        if (staff == null) {
            return false;
        }
        staff.setIsActive(true);
        return staffDAO.update(staff);
    }

    public boolean deleteStaff(int staffId) { return deactivateStaff(staffId); }

    private boolean validateStaff(Staff staff) {
        if (staff == null) {
            return false;
        }
        if (staff.getUsername() == null || staff.getUsername().trim().isEmpty()) {
            return false;
        }
        if (staff.getPasswordHash() == null || staff.getPasswordHash().length() < 4) {
            return false;
        }
        if (staff.getFullName() == null || staff.getFullName().trim().isEmpty()) {
            return false;
        }
        if (staff.getRole() == null || (!staff.getRole().equals("admin") && !staff.getRole().equals("salesman") && !staff.getRole().equals("baker") && !staff.getRole().equals("delivery") && !staff.getRole().equals("manager"))) {
            return false;
        }
        if (staff.getPhone() != null && !staff.getPhone().trim().isEmpty() && !isValidPhone(staff.getPhone())) {
            return false;
        }
        if (staff.getEmail() != null && !staff.getEmail().trim().isEmpty() && !isValidEmail(staff.getEmail())) {
            return false;
        }
        return true;
    }

    private boolean isValidPhone(String phone) {
        return Pattern.matches("^\\+?[0-9\\-\\s]{10,15}Rs.", phone);
    }

    private boolean isValidEmail(String email) {
        return Pattern.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+Rs.", email);
    }
}