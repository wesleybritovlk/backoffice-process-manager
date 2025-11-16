CREATE TABLE comments (
    id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
    process_id UUID NOT NULL REFERENCES processes(id),
    created_by UUID NOT NULL REFERENCES users(id),
    message TEXT,
    replied_to UUID REFERENCES comments(id),
    seen_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMPTZ
);