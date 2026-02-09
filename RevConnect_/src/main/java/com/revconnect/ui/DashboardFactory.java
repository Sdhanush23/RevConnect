package com.revconnect.ui;

import com.revconnect.model.User;

public class DashboardFactory {

    public static Dashboard create(User user) {

        return switch (user.getUserType().toUpperCase()) {
            case "PERSONAL" -> new PersonalDashboard();
            case "CREATOR" -> new CreatorDashboard();
            case "BUSINESS" -> new BusinessDashboard();
            default -> throw new IllegalArgumentException("Invalid user type");
        };
    }
}
