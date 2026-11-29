package com.example.employee_management_app;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Additional employee fields missing from the original profile screen. */
public class HrDetailsActivity extends AppCompatActivity {
    private static final String[] GENDER_VALUES={"","male","female","other"};
    private int employeeId;
    private EditText dob, address, hire, citizenId, taxCode, probationEnd;
    private Spinner genderSpinner;
    private Spinner managerSpinner, employmentSpinner;
    private TextView companyInfo;
    private final List<Integer> managerIds = new ArrayList<>();
    private ArrayAdapter<String> managerAdapter;
    private int originalManagerId = 0;
    private String originalEmployment = "";
    private boolean profileLoaded = false, managersLoaded = false;
    private boolean hrManager;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        employeeId = getIntent().getIntExtra("EMPLOYEE_ID", TokenManager.getInstance(this).getUserId());
        hrManager = HrUi.managerHr(this);
        boolean personal = employeeId == TokenManager.getInstance(this).getUserId();
        boolean editable = personal || HrUi.hr(this)
                || "admin".equalsIgnoreCase(TokenManager.getInstance(this).getRole());
        LinearLayout root = HrUi.page(this, "Thông tin hồ sơ mở rộng");
        companyInfo = HrUi.label(root, "Đang tải thông tin…");
        dob = HrUi.input(root, "Ngày sinh — chạm để chọn ngày");
        attachDatePicker(dob);
        HrUi.label(root, "Giới tính");
        genderSpinner = new Spinner(this);
        root.addView(genderSpinner);
        ArrayAdapter<String> genderAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"— Chọn giới tính —", "Nam", "Nữ", "Khác"});
        genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        genderSpinner.setAdapter(genderAdapter);
        address = HrUi.input(root, "Địa chỉ");
        if (HrUi.hr(this)) {
            HrUi.section(root, "Thông tin định danh và thuế");
            citizenId = HrUi.input(root, "CCCD (12 chữ số)");
            taxCode = HrUi.input(root, "Mã số thuế (10 chữ số, có thể thêm -xxx)");
            citizenId.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
            citizenId.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(12)});
            taxCode.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(14)});
        }
        HrUi.label(root, "Quản lý trực tiếp (không bắt buộc)");
        managerSpinner = new Spinner(this);
        root.addView(managerSpinner);
        managerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, new ArrayList<String>());
        managerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        managerSpinner.setAdapter(managerAdapter);
        managerIds.add(0);
        managerAdapter.add("Không có quản lý trực tiếp");
        managerSpinner.setEnabled(false);
        hire = HrUi.input(root, "Ngày vào làm — chạm để chọn (Trưởng phòng HR)");
        attachDatePicker(hire);
        if (hrManager) {
            probationEnd = HrUi.input(root, "Ngày hết thử việc — chạm để chọn");
            attachDatePicker(probationEnd);
        }
        HrUi.label(root, "Trạng thái làm việc");
        employmentSpinner = new Spinner(this);
        root.addView(employmentSpinner);
        employmentSpinner.setEnabled(false);

        dob.setEnabled(editable);
        genderSpinner.setEnabled(editable);
        address.setEnabled(editable);
        hire.setEnabled(hrManager);
        if (editable) HrUi.button(root, "Lưu thông tin cho phép", this::save);
        HrUi.secondary(root, "Tải lại", this::load);
        if (hrManager) loadManagers();
        load();
    }

    private void loadManagers() {
        HrUi.call(this, HrUi.api(this).managerOptions(employeeId), data -> {
            // Chỉ đưa trưởng phòng đang hoạt động vào danh sách; không có thông tin nhạy cảm.
            managerIds.clear();
            managerAdapter.clear();
            managerIds.add(0);
            managerAdapter.add("Không có quản lý trực tiếp");
            for (Map<String, Object> item : HrUi.rows(data)) {
                int id = HrUi.n(item.get("id"));
                if (id <= 0 || id == employeeId) continue;
                managerIds.add(id);
                managerAdapter.add(HrUi.s(item.get("full_name")) + " – "
                        + HrUi.s(item.get("department_name")) + " (#" + id + ")");
            }
            managersLoaded = true;
            managerSpinner.setEnabled(hrManager);
            selectCurrentManager();
        });
    }

    private void selectCurrentManager() {
        if (!profileLoaded) return;
        if (!hrManager || !managersLoaded) {
            // Read-only accounts should still see the saved manager ID, not a false "none".
            managerIds.clear();
            managerAdapter.clear();
            managerIds.add(0);
            managerAdapter.add("Không có quản lý trực tiếp");
            if (originalManagerId > 0) {
                managerIds.add(originalManagerId);
                managerAdapter.add("Quản lý hiện tại #" + originalManagerId + " (chỉ HR thay đổi)");
            }
            managerSpinner.setSelection(originalManagerId > 0 ? 1 : 0);
            return;
        }
        int index = managerIds.indexOf(originalManagerId);
        if (index < 0 && originalManagerId > 0) {
            // Hồ sơ cũ có quản lý bị khóa / đã nghỉ / không còn là manager:
            // Hiển thị nguyên giá trị cũ để không âm thầm xóa khi lưu trường khác.
            managerIds.add(originalManagerId);
            managerAdapter.add("Quản lý cũ #" + originalManagerId + " (không còn khả dụng)");
            index = managerIds.size() - 1;
        }
        managerSpinner.setSelection(Math.max(0, index));
    }

    private void showEmploymentStatus(String value) {
        ArrayList<String> labels = new ArrayList<>();
        int selection;
        if ("left".equals(value)) {
            labels.add("Đã nghỉ việc (chỉ BOD phê duyệt)");
            selection = 0;
        } else {
            labels.add("Chọn trạng thái");
            labels.add("Thử việc");
            labels.add("Đang làm");
            selection = "probation".equals(value) ? 1 : "working".equals(value) ? 2 : 0;
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, labels);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        employmentSpinner.setAdapter(adapter);
        employmentSpinner.setSelection(selection);
        employmentSpinner.setEnabled(hrManager && !"left".equals(value));
    }

    private void load() {
        HrUi.call(this, HrUi.api(this).profile(employeeId), data -> {
            Map<String, Object> p = HrUi.map(data);
            companyInfo.setText("Hồ sơ #" + employeeId + " | " + HrUi.s(p.get("full_name")) + "\n"
                    + "Phòng: " + HrUi.s(p.get("dept_name"))
                    + " | Chức vụ: " + HrUi.s(p.get("position_name")) + "\n"
                    + "Lương cơ bản (nếu có quyền): " + HrUi.s(p.get("base_salary")) + "\n"
                    + "Trạng thái tài khoản: " + (HrUi.n(p.get("status")) == 1 ? "Hoạt động" : "Đã khóa"));
            dob.setText(HrUi.s(p.get("birth_date")));
            String savedGender = HrUi.s(p.get("gender"));
            int genderIndex = 0;
            for (int i = 0; i < GENDER_VALUES.length; i++) if (GENDER_VALUES[i].equals(savedGender)) genderIndex = i;
            genderSpinner.setSelection(genderIndex);
            address.setText(HrUi.s(p.get("address")));
            hire.setText(HrUi.s(p.get("hire_date")));
            if (citizenId != null) citizenId.setText(HrUi.s(p.get("citizen_id")));
            if (taxCode != null) taxCode.setText(HrUi.s(p.get("tax_code")));
            if (probationEnd != null) probationEnd.setText(HrUi.s(p.get("probation_end_date")));
            originalManagerId = HrUi.n(p.get("direct_manager_id"));
            originalEmployment = HrUi.s(p.get("employment_status"));
            showEmploymentStatus(originalEmployment);
            profileLoaded = true;
            selectCurrentManager();
        });
    }

    private void save() {
        if (!profileLoaded) {
            Toast.makeText(this, "Chưa tải xong hồ sơ", Toast.LENGTH_SHORT).show();
            return;
        }
        String birthValue = nil(dob), hireValue = nil(hire);
        if (!HrDateRules.atLeast18AtHire(birthValue, hireValue)) {
            hire.setError("Ngày vào làm phải từ ngày đủ 18 tuổi");
            hire.requestFocus();
            return;
        }
        Map<String, Object> body = new HashMap<>();
        body.put("id", employeeId);
        body.put("birth_date", birthValue);
        body.put("gender", selectedGender());
        body.put("address", nil(address));
        if (citizenId != null) body.put("citizen_id", nil(citizenId));
        if (taxCode != null) body.put("tax_code", nil(taxCode));
        if (hrManager) {
            body.put("probation_end_date", nil(probationEnd));
            if (managersLoaded && managerSpinner.getSelectedItemPosition() >= 0) {
                int managerId = managerIds.get(managerSpinner.getSelectedItemPosition());
                if (managerId != originalManagerId) body.put("direct_manager_id", managerId == 0 ? null : managerId);
            }
            body.put("hire_date", hireValue);
            if (!"left".equals(originalEmployment)) {
                int chosen = employmentSpinner.getSelectedItemPosition();
                String status = chosen == 1 ? "probation" : chosen == 2 ? "working" : "";
                if (!status.isEmpty() && !status.equals(originalEmployment)) body.put("employment_status", status);
            }
        }
        HrUi.call(this, HrUi.api(this).updateProfile(body), data -> {
            Toast.makeText(this, "Đã lưu thông tin hành chính", Toast.LENGTH_SHORT).show();
            load();
        });
    }

    private String selectedGender() {
        int chosen = genderSpinner.getSelectedItemPosition();
        if (chosen <= 0 || chosen >= GENDER_VALUES.length) return null;
        return GENDER_VALUES[chosen];
    }

    private void attachDatePicker(EditText field) {
        field.setFocusable(false);
        field.setOnClickListener(v -> {
            if (!field.isEnabled()) return;
            Calendar cal = Calendar.getInstance();
            String current = field.getText().toString().trim();
            if (current.matches("\\d{4}-\\d{2}-\\d{2}")) {
                String[] parts = current.split("-");
                cal.set(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]) - 1, Integer.parseInt(parts[2]));
            }
            new DatePickerDialog(this, (view, year, month, day) ->
                    field.setText(String.format(java.util.Locale.US, "%04d-%02d-%02d", year, month + 1, day)),
                    cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
        });
    }

    private String nil(EditText editText) {
        String value = editText.getText().toString().trim();
        return value.isEmpty() ? null : value;
    }
}
