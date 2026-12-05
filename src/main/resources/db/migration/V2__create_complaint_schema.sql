
CREATE TABLE complaints (

    id UUID PRIMARY KEY,

    reference_number VARCHAR(40) NOT NULL UNIQUE,

    customer_id UUID NOT NULL,

    assigned_agent_id UUID,

    category VARCHAR(40) NOT NULL,

    priority VARCHAR(20) NOT NULL,

    status VARCHAR(30) NOT NULL,

    subject VARCHAR(200) NOT NULL,

    description TEXT NOT NULL,

    sla_deadline TIMESTAMP NOT NULL,

    created_at TIMESTAMP NOT NULL,

    updated_at TIMESTAMP NOT NULL,

    CONSTRAINT fk_complaint_customer
        FOREIGN KEY (customer_id)
        REFERENCES users(id),

    CONSTRAINT fk_complaint_agent
        FOREIGN KEY (assigned_agent_id)
        REFERENCES users(id)
);

CREATE TABLE complaint_assignments (

    id UUID PRIMARY KEY,

    complaint_id UUID NOT NULL,

    agent_id UUID NOT NULL,

    assigned_by UUID NOT NULL,

    assigned_at TIMESTAMP NOT NULL,

    CONSTRAINT fk_assignment_complaint
        FOREIGN KEY (complaint_id)
        REFERENCES complaints(id),

    CONSTRAINT fk_assignment_agent
        FOREIGN KEY (agent_id)
        REFERENCES users(id),

    CONSTRAINT fk_assignment_assigner
        FOREIGN KEY (assigned_by)
        REFERENCES users(id)
);

CREATE INDEX idx_complaint_customer
    ON complaints(customer_id);

CREATE INDEX idx_complaint_agent
    ON complaints(assigned_agent_id);

CREATE INDEX idx_complaint_status
    ON complaints(status);

CREATE INDEX idx_complaint_priority
    ON complaints(priority);

CREATE INDEX idx_complaint_sla
    ON complaints(sla_deadline);

CREATE INDEX idx_assignment_complaint
    ON complaint_assignments(complaint_id);
