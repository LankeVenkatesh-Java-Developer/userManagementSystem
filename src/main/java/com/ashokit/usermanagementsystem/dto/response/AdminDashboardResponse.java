package com.ashokit.usermanagementsystem.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdminDashboardResponse {

    private long totalUsers;
    private long activeUsers;
    private long disabledUsers;
    private long totalAdmins;
    private long totalCounsellors;
    private long newThisMonth;
    private List<CounsellorResponse> recentRegistrations;
}
