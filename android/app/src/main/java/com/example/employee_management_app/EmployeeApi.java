package com.example.employee_management_app;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Query;
import retrofit2.http.Header;

public interface EmployeeApi {
    @GET("hr_reports.php?action=overview")
    Call<com.google.gson.JsonObject> getHrReports(@Query("year") int year, @Query("month") int month);
    @GET("proposals.php?action=access")
    Call<ApiResponse> getProposalAccess();

    @GET("proposals.php?action=list")
    Call<ProposalListResponse> getProposals(@Query("status") String status, @Query("type") String type);

    @POST("proposals.php?action=approve")
    Call<ApiResponse> approveProposal(@Body ProposalApproveRequest request);

    // Ho so chi tiet 1 nhan vien
    @GET("employees.php?action=detail")
    Call<EmployeeDetailResponse> getDetail(@Query("id") int employeeId);

    // So lieu tong quan cho Admin
    @GET("leaves_salaries.php?action=dashboard")
    Call<DashboardResponse> getDashboard();

    // Cham cong vao / ra
    @POST("attendances.php?action=checkin")
    Call<AttendanceResponse> checkIn(@Body CheckinRequest request);

    @POST("attendances.php?action=checkout")
    Call<AttendanceResponse> checkOut(@Body CheckinRequest request);

    // Sinh trac hoc (biometrics.php): dang ky/trang thai/xoa khuon mat
    @POST("biometrics.php?action=face-enroll")
    Call<ApiResponse> faceEnroll(@Body FaceEnrollRequest request);

    @GET("biometrics.php?action=face-status")
    Call<FaceStatusResponse> faceStatus();

    @POST("biometrics.php?action=face-remove")
    Call<ApiResponse> faceRemove(@Body FaceRemoveRequest request);

    // Danh ba toi thieu cho man Bang luong (admin/Ke toan/Truong phong HR):
    // trang Quan ly nhan vien da siet theo phong nen spinner luong dung duong rieng.
    @GET("employees.php?action=directory")
    Call<EmployeeListResponse> getDirectory();

    // Danh sach nhan vien (Admin)
    @GET("employees.php?action=list")
    Call<EmployeeListResponse> getEmployees(@Query("search") String search);

    @GET("employees.php?action=list")
    Call<EmployeeListResponse> getEmployees(@Query("search") String search,
                                            @Query("dept_id") Integer departmentId,
                                            @Query("page") int page,
                                            @Query("limit") int limit,
                                            @Query("sort") String sort);

    @GET("employees.php?action=list")
    Call<EmployeeListResponse> getEmployees(@Query("search") String search,
                                            @Query("dept_id") Integer departmentId,
                                            @Query("page") int page,
                                            @Query("limit") int limit,
                                            @Query("sort") String sort,
                                            @Query("search_mode") String searchMode);

    @GET("employees.php?action=positions")
    Call<PositionListResponse> getPositions();

    // Chuc vu theo phong ban (kem chuc vu dung chung)
    @GET("employees.php?action=positions")
    Call<PositionListResponse> getPositions(@Query("dept_id") int departmentId);

    @GET("departments.php?action=list")
    Call<DepartmentListResponse> listDepartments();

    @POST("departments.php?action=create")
    Call<ApiResponse> createDepartment(@Body DepartmentMutationRequest request);

    @POST("departments.php?action=update")
    Call<ApiResponse> updateDepartment(@Body DepartmentMutationRequest request);

    @POST("departments.php?action=delete")
    Call<ApiResponse> deleteDepartment(@Body DepartmentMutationRequest request);

    @POST("employees.php?action=delete")
    Call<ApiResponse> deleteEmployee(@Body SalaryFinalizeRequest request);

    @Multipart
    @POST("import_employees.php")
    Call<EmployeeImportResponse> importEmployees(@Part("requester_id") okhttp3.RequestBody requesterId,
                                                  @Part okhttp3.MultipartBody.Part file);


    // Task 22: keep this separate from the team's other employee APIs.
    @Multipart
    @POST("import_batches.php?action=sync")
    Call<EmployeeBatchResponse> syncImportBatch(
            @Part("requester_id") okhttp3.RequestBody requesterId,
            @Part("batch_id") okhttp3.RequestBody batchId,
            @Part okhttp3.MultipartBody.Part file);

    @POST("import_batches.php?action=rollback")
    Call<EmployeeBatchResponse> rollbackImportBatch(@Body ImportBatchActionRequest request);

    @GET("import_batches.php?action=list")
    Call<EmployeeBatchResponse> getImportBatchHistory(@Query("requester_id") int requesterId);

    @GET("import_batches.php?action=detail")
    Call<EmployeeBatchResponse> getImportBatchDetail(
            @Query("requester_id") int requesterId, @Query("batch_id") long batchId);

    @GET("employees.php?action=departments")
    Call<DepartmentListResponse> getDepartments();

    // Sua ho so: nhan vien chi doi duoc ho ten, admin doi duoc het
    @POST("employees.php?action=update")
    Call<ApiResponse> updateEmployee(@Body UpdateEmployeeRequest request);

    // Khoa / mo tai khoan (admin moi phong / manager cung phong)
    @POST("employees.php?action=set-status")
    Call<ApiResponse> setStatus(@Body SetStatusRequest request);

    // Only admin may delete employee; server verifies role and identity.
    @POST("employees.php?action=delete")
    Call<ApiResponse> deleteEmployee(@Body DeleteEmployeeRequest request);

    // Upload anh dai dien
    @Multipart
    @POST("employees.php?action=upload-avatar")
    Call<AvatarResponse> uploadAvatar(
            @Part("employee_id") okhttp3.RequestBody employeeId,
            @Part("requester_id") okhttp3.RequestBody requesterId,
            @Part okhttp3.MultipartBody.Part avatar);

    // Nghi phep (leaves_salaries.php)
    @POST("leaves_salaries.php?action=leave-create")
    Call<ApiResponse> createLeave(@Body LeaveCreateRequest request);

    @GET("leaves_salaries.php?action=leave-list")
    Call<LeaveListResponse> getMyLeaves(@Query("employee_id") int employeeId);

    // Khu vuc duyet phep: don cho duyet (xep dau) + don da xu ly kem nguoi duyet.
    @GET("leaves_salaries.php?action=leave-list")
    Call<LeaveListResponse> getPendingLeaves();

    @POST("leaves_salaries.php?action=leave-approve")
    Call<ApiResponse> approveLeave(@Body LeaveApproveRequest request);

    // So du quy phep nam
    @GET("leaves_salaries.php?action=leave-balance")
    Call<LeaveBalanceResponse> getLeaveBalance(@Query("employee_id") int employeeId, @Query("year") int year);

    // Lich vang theo thang (pham vi phong/cong ty do server quyet)
    @GET("leaves_salaries.php?action=leave-calendar")
    Call<LeaveCalendarResponse> getLeaveCalendar(@Query("month") int month, @Query("year") int year);

    // Giai trinh quen cham cong (attendances.php)
    @POST("attendances.php?action=explanation-create")
    Call<ApiResponse> createExplanation(@Body ExplanationCreateRequest request);

    @GET("attendances.php?action=explanation-list")
    Call<ExplanationListResponse> getMyExplanations(@Query("employee_id") int employeeId);

    @GET("attendances.php?action=explanation-list")
    Call<ExplanationListResponse> getExplanationQueue();

    @POST("attendances.php?action=explanation-approve")
    Call<ApiResponse> approveExplanation(@Body LeaveApproveRequest request);

    @GET("attendances.php?action=report")
    Call<AttendanceReportResponse> getAttendanceReport(
            @Query("date") String date,
            @Query("month") Integer month,
            @Query("year") Integer year,
            @Query("dept_id") Integer deptId);

    // Xuat bang cong 1 thang ra CSV
    @GET("attendances.php?action=attendance-export")
    Call<okhttp3.ResponseBody> exportAttendance(@Query("month") int month, @Query("year") int year);

    // Luong (leaves_salaries.php)
    @GET("leaves_salaries.php?action=salary-list")
    Call<SalaryListResponse> getSalaries(@Query("employee_id") int employeeId, @Query("year") int year);

    // Bang luong tong hop toan cong ty theo thang (chi Admin + phong Ke toan)
    @GET("leaves_salaries.php?action=salary-overview")
    Call<SalaryOverviewResponse> getSalaryOverview(@Query("month") int month, @Query("year") int year);

    // Tinh luong tu dong theo ngay cong cho ca thang (chi admin/manager)
    @POST("leaves_salaries.php?action=salary-generate")
    Call<SalaryGenerateResponse> generateSalaries(@Body SalaryGenerateRequest request);

    // Sua phu cap/tang ca/thuong/khau tru cua bang luong nhap (chi admin/manager)
    @POST("leaves_salaries.php?action=salary-adjust")
    Call<ApiResponse> adjustSalary(@Body SalaryAdjustRequest request);

    // Chot 1 dong bang luong (chi admin/manager)
    @POST("leaves_salaries.php?action=salary-finalize")
    Call<ApiResponse> finalizeSalary(@Body SalaryFinalizeRequest request);

    @POST("leaves_salaries.php?action=salary-bod-approve")
    Call<ApiResponse> approveSalaryBod(@Body SalaryFinalizeRequest request);

    // Mo lai bang luong da chot (chi admin)
    @POST("leaves_salaries.php?action=salary-unfinalize")
    Call<ApiResponse> unfinalizeSalary(@Body SalaryFinalizeRequest request);

    // Danh dau da tra luong cho dong da chot (Admin + Ke toan truong)
    @POST("leaves_salaries.php?action=salary-paid")
    Call<ApiResponse> paidSalary(@Body SalaryPaidRequest request);

    // Lich su thay doi cua 1 dong bang luong
    @GET("leaves_salaries.php?action=salary-history")
    Call<SalaryHistoryResponse> getSalaryHistory(@Query("salary_id") int salaryId);

    // Xuat bang luong 1 thang ra CSV (Admin + phong Ke toan)
    @GET("leaves_salaries.php?action=salary-export")
    Call<okhttp3.ResponseBody> exportSalary(@Query("month") int month, @Query("year") int year);

    // Phu cap co dinh theo chinh sach
    @GET("leaves_salaries.php?action=salary-policies")
    Call<SalaryPoliciesResponse> getSalaryPolicies();

    @POST("leaves_salaries.php?action=salary-policy-save")
    Call<ApiResponse> saveSalaryPolicy(@Body SalaryPolicySaveRequest request);

    @POST("leaves_salaries.php?action=salary-policy-delete")
    Call<ApiResponse> deleteSalaryPolicy(@Body SalaryFinalizeRequest request);

    @GET("settings.php?action=get")
    Call<SettingsResponse> getSettings();

    class SettingsResponse extends ApiResponse {
        private java.util.Map<String, String> data;
        public java.util.Map<String, String> getData() { return data; }
    }

    @POST("settings.php?action=save")
    Call<ApiResponse> saveSettings(@Body java.util.Map<String, String> settings);

    // Phan he BOD (bod.php) - Dashboard Ban Giam doc (chuyen tu nhanh vu_ngoc_BOD cua Ngoc, 27/11/2026)
    @GET("bod.php?action=dashboard")
    Call<BodDashboardResponse> getBodDashboard();

    @GET("bod.php?action=employee-statistics")
    Call<BodEmployeeStatsResponse> getBodEmployeeStats();

    @GET("bod.php?action=salary-statistics")
    Call<BodSalaryStatsResponse> getBodSalaryStats();

    @GET("bod.php?action=attendance-statistics")
    Call<BodAttendanceStatsResponse> getBodAttendanceStats(@Query("month") Integer month, @Query("year") Integer year);

    @GET("bod.php?action=leave-statistics")
    Call<BodLeaveStatsResponse> getBodLeaveStats(@Query("month") Integer month, @Query("year") Integer year);

    @GET("bod.php?action=employee-movements")
    Call<BodMovementsResponse> getBodMovements();

    @GET("bod.php?action=export-report")
    Call<okhttp3.ResponseBody> exportBodReport(@Query("month") int month, @Query("year") int year);

    // Trang chu: trang thai cham cong hom nay + bang tin cong ty
    @GET("attendances.php?action=today")
    Call<AttendanceTodayResponse> getAttendanceToday();

    @GET("announcements.php?action=list")
    Call<AnnouncementResponse> getAnnouncements();

    // Trung tam thong bao (chi cua chinh minh)
    @GET("leaves_salaries.php?action=notify-list")
    Call<NotificationListResponse> getNotifications();

    @POST("leaves_salaries.php?action=notify-read")
    Call<ApiResponse> markNotificationRead(@Body NotificationReadRequest request);
}
