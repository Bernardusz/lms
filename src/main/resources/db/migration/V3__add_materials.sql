CREATE TABLE materials (
    id UUID PRIMARY KEY,
    course_id UUID NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_materials_course
    FOREIGN KEY (course_id)
    REFERENCES courses (id)
    ON DELETE CASCADE
);

CREATE INDEX idx_materials_course_id
    ON materials (course_id);

CREATE TABLE material_attachments (
    id UUID PRIMARY KEY,
    material_id UUID NOT NULL NOT NULL REFERENCES assessments (id) ON DELETE CASCADE,
    type VARCHAR(32) NOT NULL, -- DRIVE_FILE or EXTERNAL_LINK
    drive_file_id VARCHAR(255) NULL,
    url TEXT NULL,
    display_name VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_materials_attachment_type
        CHECK (type IN ('DRIVE_FILE', 'EXTERNAL_LINK'))
);

CREATE INDEX idx_material_attachments_material_id
    ON material_attachments (material_id);