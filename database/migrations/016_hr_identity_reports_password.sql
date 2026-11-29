-- Apply after 015. Existing accounts retain their current password state.
ALTER TABLE employees
  ADD COLUMN citizen_id VARCHAR(12) NULL,
  ADD COLUMN tax_code VARCHAR(14) NULL,
  ADD COLUMN bank_account VARCHAR(34) NULL,
  ADD COLUMN probation_end_date DATE NULL,
  ADD COLUMN must_change_password TINYINT(1) NOT NULL DEFAULT 0,
  ADD INDEX idx_emp_hire_status (hire_date, employment_status);
