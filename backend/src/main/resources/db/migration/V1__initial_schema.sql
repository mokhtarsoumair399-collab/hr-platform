create table user_accounts (
  id uuid primary key,
  email varchar(255) not null unique,
  password_hash varchar(255) not null,
  enabled boolean not null,
  email_verified boolean not null,
  created_at timestamptz not null
);

create table user_roles (
  user_id uuid not null references user_accounts(id) on delete cascade,
  role varchar(32) not null,
  primary key (user_id, role)
);

create table refresh_tokens (
  id uuid primary key,
  user_id uuid not null references user_accounts(id) on delete cascade,
  token varchar(1200) not null unique,
  expires_at timestamptz not null,
  revoked_at timestamptz
);

create table employees (
  id uuid primary key,
  employee_number varchar(64) not null unique,
  first_name varchar(120) not null,
  last_name varchar(120) not null,
  work_email varchar(255) not null unique,
  phone varchar(64),
  department varchar(120),
  job_title varchar(120),
  hire_date date,
  profile_picture_path varchar(1000),
  status varchar(32) not null,
  emergency_contact_name varchar(255),
  emergency_contact_relationship varchar(120),
  emergency_contact_phone varchar(64),
  bank_name varchar(255),
  bank_account_number varchar(255),
  bank_routing_number varchar(255)
);

create table leave_requests (
  id uuid primary key,
  employee_id uuid not null,
  leave_type varchar(120) not null,
  starts_on date not null,
  ends_on date not null,
  reason varchar(1000) not null,
  status varchar(32) not null,
  decision_reason varchar(1000),
  reviewed_by uuid,
  reviewed_at timestamptz,
  submitted_at timestamptz not null
);

create table attendance_records (
  id uuid primary key,
  employee_id uuid not null,
  work_date date not null,
  clock_in_at timestamptz,
  clock_out_at timestamptz,
  clock_in_location varchar(255),
  clock_out_location varchar(255),
  late boolean not null,
  early_departure boolean not null
);

create table payroll_runs (
  id uuid primary key,
  employee_id uuid not null,
  payroll_month varchar(16) not null,
  basic_salary numeric(19, 2) not null,
  allowances numeric(19, 2) not null,
  deductions numeric(19, 2) not null,
  payslip_path varchar(1000)
);

create table employee_documents (
  id uuid primary key,
  employee_id uuid not null references employees(id) on delete cascade,
  document_type varchar(120) not null,
  original_filename varchar(255) not null,
  content_type varchar(255) not null,
  size_bytes bigint not null,
  storage_path varchar(1000) not null,
  uploaded_at timestamptz not null
);

create table notifications (
  id uuid primary key,
  recipient varchar(255) not null,
  title varchar(255) not null,
  message varchar(2000) not null,
  read boolean not null,
  created_at timestamptz not null
);

create table audit_logs (
  id uuid primary key,
  actor varchar(255) not null,
  action varchar(255) not null,
  resource varchar(255) not null,
  occurred_at timestamptz not null,
  metadata varchar(4000)
);
