package com.abhishek.ems.notification;

import com.abhishek.ems.enums.LeaveStatus;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class NotificationMessageBuilder {

    public String buildWelcomeEmailSubject() {
        return "Welcome to the Organization";
    }

    public String buildWelcomeEmailBody(String fullName, Long employeeId, String departmentName, String email) {
        return String.format("""
                Dear %s,

                Welcome to our organization!

                Employee Details:
                - Employee ID: %d
                - Department: %s
                - Email: %s

                We are excited to have you on board. Your account has been created successfully.

                Best regards,
                HR Team
                """,
                fullName, employeeId, departmentName, email);
    }

    public String buildLeaveSubmittedSubject() {
        return "Leave Request Submitted - PENDING";
    }

    public String buildLeaveSubmittedBody(String fullName, Long requestId, LocalDate startDate, LocalDate endDate,
            LeaveStatus status) {
        return String.format("""
                Dear %s,

                Your leave request has been submitted and is currently PENDING.

                Leave Request Details:
                - Request ID: %d
                - Leave Period: %s to %s
                - Status: %s

                You will be notified once a decision has been made.

                Best regards,
                HR Team
                """,
                fullName, requestId, startDate, endDate, status);
    }

    public String buildLeaveStatusUpdateSubject(LeaveStatus status) {
        return "Leave Request Status Update - " + status;
    }

    public String buildLeaveStatusUpdateBody(String fullName, Long requestId, LocalDate startDate, LocalDate endDate,
            LeaveStatus status, String updatedBy) {
        return String.format("""
                Dear %s,

                Your leave request status has been updated.

                Leave Request Details:
                - Request ID: %d
                - Leave Period: %s to %s
                - Current Status: %s
                - Updated By: %s

                For any questions, please contact your manager or HR department.

                Best regards,
                HR Team
                """,
                fullName, requestId, startDate, endDate, status, updatedBy);
    }
}
