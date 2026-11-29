-- Apply once after 016. Keep existing employees.bank_account values unchanged.
ALTER TABLE employees
  ADD COLUMN bank_name VARCHAR(100) NULL AFTER bank_account;

CREATE TABLE employee_bank_requests (
  employee_id INT NOT NULL PRIMARY KEY,
  bank_name VARCHAR(100) NOT NULL,
  bank_account VARCHAR(34) NOT NULL,
  status VARCHAR(16) NOT NULL DEFAULT 'pending',
  version INT NOT NULL DEFAULT 1,
  requested_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  reviewed_by INT NULL,
  reviewed_at DATETIME NULL,
  review_note VARCHAR(500) NULL,
  CONSTRAINT fk_ebr_employee FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE RESTRICT,
  CONSTRAINT fk_ebr_reviewer FOREIGN KEY (reviewed_by) REFERENCES employees(id) ON DELETE SET NULL,
  CHECK (status IN ('pending', 'approved', 'rejected')),
  INDEX idx_ebr_status (status, requested_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
