ALTER TABLE alumni_profiles
    ADD COLUMN graduation_year INTEGER;

ALTER TABLE alumni_profiles
    ADD CONSTRAINT chk_alumni_graduation_year
    CHECK (graduation_year IS NULL OR graduation_year BETWEEN 1950 AND 2200);
