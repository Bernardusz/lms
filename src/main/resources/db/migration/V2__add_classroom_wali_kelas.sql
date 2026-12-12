ALTER TABLE classrooms
    ADD COLUMN wali_kelas_user_id UUID NULL;

ALTER TABLE classrooms
    ADD CONSTRAINT fk_classrooms_wali_kelas_user
        FOREIGN KEY (wali_kelas_user_id)
            REFERENCES users (id)
            ON DELETE SET NULL;

CREATE INDEX idx_classrooms_wali_kelas_user_id
    ON classrooms (wali_kelas_user_id);