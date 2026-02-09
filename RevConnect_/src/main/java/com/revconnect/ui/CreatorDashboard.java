package com.revconnect.ui;

import com.revconnect.model.User;
import com.revconnect.service.AnalyticsService;

import java.util.Scanner;

public class CreatorDashboard extends PersonalDashboard {

    @Override
    protected void showExtraOptions(int startNumber) {
        System.out.println(startNumber + ". View My Analytics 📊");
    }

    @Override
    protected int getExtraOptionCount() {
        return 1;
    }


    @Override
    protected boolean handleExtraOption(int choice, User user, Scanner sc) {

        switch (choice) {

            case 33:
                AnalyticsService analyticsService = new AnalyticsService();
                analyticsService.showAnalytics(user.getUserId());
                return true;

            default:
                return false;
        }
    }
}






























