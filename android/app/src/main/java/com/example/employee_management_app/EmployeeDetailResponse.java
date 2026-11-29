package com.example.employee_management_app;

import com.google.gson.annotations.SerializedName;

public class EmployeeDetailResponse {
    @SerializedName("success")
    private boolean success;

    @SerializedName("data")
    private Detail data;

    public boolean isSuccess() {
        return success;
    }

    public Detail getData() {
        return data;
    }

    public static class Detail {
        private int id;
        private String username;
        private String full_name;
        private String phone;
        private String email;
        private String base_salary;

        private int status;
        private int role_id;
        private int department_id;
        private int position_id;
        private String created_at;
        private String hire_date;
        private String citizen_id;
        private String tax_code;
        private String bank_account;
        private String bank_name;

        @SerializedName("avatar_url")
        private String avatarUrl;

        @SerializedName("dept_name")
        private String deptName;

        @SerializedName("position_name")
        private String positionName;

        public int getId() { return id; }
        public String getUsername() { return username; }
        public String getFullName() { return full_name; }
        public String getPhone() { return phone; }
        public String getEmail() { return email; }
        public String getBaseSalary() { return base_salary; }
        public String getAvatarUrl() { return avatarUrl; }
        public int getStatus() { return status; }
        public int getRoleId() { return role_id; }
        public int getDepartmentId() { return department_id; }
        public int getPositionId() { return position_id; }
        public String getCreatedAt() { return created_at; }
        public String getHireDate() { return hire_date; }
        public String getCitizenId() { return citizen_id; }
        public String getTaxCode() { return tax_code; }
        public String getBankAccount() { return bank_account; }
        public String getBankName() { return bank_name; }
        public String getDeptName() { return deptName; }
        public String getPositionName() { return positionName; }
    }
}
