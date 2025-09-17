CREATE TYPE user_role AS ENUM (
    'SUPER_ADMIN',
    'BANK_ADMIN',
    'ORGANIZATION_ADMIN',
    'EMPLOYEE'
);

CREATE TYPE workflow_status AS ENUM (
    'PENDING',
    'APPROVED',
    'REJECTED',

    'PENDING_DOCUMENT_UPLOAD',
    'PENDING_ORG_APPROVAL',
    'PENDING_VERIFICATION',
    'VERIFIED',

    'ACTIVE',
    'INACTIVE',
    'DISABLED',

    'PENDING_APPROVAL',
    'PROCESSING',
    'COMPLETED',
    'FAILED',
    'COMPLETED_WITH_EXCEPTIONS'
);

CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    full_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role user_role NOT NULL,
    account_status workflow_status NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE organizations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) UNIQUE NOT NULL,
    verification_status workflow_status NOT NULL DEFAULT 'PENDING_DOCUMENT_UPLOAD',
    account_status workflow_status NOT NULL DEFAULT 'INACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE organization_bank_accounts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID UNIQUE NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    balance DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE bank_admin_organization_assignments (
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, organization_id)
);

CREATE TABLE employees (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE RESTRICT,
    user_id UUID UNIQUE NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    bank_account_details_encrypted TEXT,
    bank_account_status workflow_status NOT NULL,
    account_status workflow_status NOT NULL DEFAULT 'INACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE organization_onboarding_applications (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID UNIQUE NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    verification_document_url VARCHAR(512),
    status workflow_status NOT NULL,
    submitted_by_user_id UUID NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    submitted_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    reviewed_by_user_id UUID REFERENCES users(id) ON DELETE RESTRICT,
    reviewed_at TIMESTAMPTZ,
    rejection_reason TEXT
);

CREATE TABLE bank_account_applications (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id UUID UNIQUE NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    kyc_document_url VARCHAR(512) NOT NULL,
    status workflow_status NOT NULL,
    submitted_by_user_id UUID NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    submitted_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    reviewed_by_user_id UUID REFERENCES users(id) ON DELETE RESTRICT,
    reviewed_at TIMESTAMPTZ,
    rejection_reason TEXT
);

CREATE TABLE bank_account_update_requests (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id UUID NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    new_bank_details_encrypted TEXT NOT NULL,
    proof_document_url VARCHAR(512) NOT NULL,
    status workflow_status NOT NULL DEFAULT 'PENDING_APPROVAL',
    requested_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    reviewed_by_user_id UUID REFERENCES users(id) ON DELETE RESTRICT,
    reviewed_at TIMESTAMPTZ,
    rejection_reason TEXT
);

CREATE TABLE organization_change_requests (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    new_name VARCHAR(255) NOT NULL,
    status workflow_status NOT NULL DEFAULT 'PENDING_APPROVAL',
    requested_by_user_id UUID NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    requested_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    reviewed_by_user_id UUID REFERENCES users(id) ON DELETE RESTRICT,
    reviewed_at TIMESTAMPTZ,
    rejection_reason TEXT
);

CREATE TABLE salary_structures (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id UUID UNIQUE NOT NULL REFERENCES employees(id) ON DELETE RESTRICT,
    basic_salary DECIMAL(15, 2) NOT NULL,
    hra DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    da DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    pf_contribution_employee DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    pf_contribution_employer DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    other_allowances DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE payroll_runs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE RESTRICT,
    payroll_month INT NOT NULL,
    payroll_year INT NOT NULL,
    status workflow_status NOT NULL,
    initiated_by_user_id UUID NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    initiated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    processed_at TIMESTAMPTZ,
    CONSTRAINT unique_org_payroll_month_year UNIQUE (organization_id, payroll_month, payroll_year)
);

CREATE TABLE skipped_employee_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    payroll_run_id UUID NOT NULL REFERENCES payroll_runs(id) ON DELETE CASCADE,
    employee_id UUID NOT NULL REFERENCES employees(id) ON DELETE RESTRICT,
    employee_full_name VARCHAR(255) NOT NULL,
    reason TEXT NOT NULL,
    logged_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE salary_disbursement_batches (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    payroll_run_id UUID REFERENCES payroll_runs(id) ON DELETE CASCADE,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE RESTRICT,
    disbursement_month INT NOT NULL,
    disbursement_year INT NOT NULL,
    total_amount DECIMAL(15, 2) NOT NULL,
    status workflow_status NOT NULL DEFAULT 'PENDING_APPROVAL',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    approved_by_user_id UUID REFERENCES users(id) ON DELETE RESTRICT,
    processed_at TIMESTAMPTZ,
    rejection_reason TEXT
);

CREATE TABLE salary_disbursement_line_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    batch_id UUID NOT NULL REFERENCES salary_disbursement_batches(id) ON DELETE RESTRICT,
    employee_id UUID NOT NULL REFERENCES employees(id) ON DELETE RESTRICT,
    net_salary_calculated DECIMAL(15, 2) NOT NULL,
    status workflow_status NOT NULL DEFAULT 'PENDING_APPROVAL',
    failure_reason TEXT,
    transaction_id VARCHAR(255)
);

CREATE TABLE concerns (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id UUID NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    subject VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    attachment_url VARCHAR(512),
    status workflow_status NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    resolved_by_user_id UUID REFERENCES users(id) ON DELETE RESTRICT,
    resolved_at TIMESTAMPTZ,
    resolution_notes TEXT
);

INSERT INTO users (id, full_name, email, password_hash, role)
VALUES ('a0000000-0000-0000-0000-000000000001', 'Super Admin', 'super.admin@propayroll.com', '$2a$12$csnn/PV0OGYiFhzti2IEMez333Peuceh903w0fo3MlJLPpuc5kVKa', 'SUPER_ADMIN');
