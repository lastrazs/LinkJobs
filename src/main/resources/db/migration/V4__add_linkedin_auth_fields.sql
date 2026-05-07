ALTER TABLE users
    ADD COLUMN linkedin_sub VARCHAR(255);

ALTER TABLE users
    ADD CONSTRAINT uq_users_linkedin_sub UNIQUE (linkedin_sub);

ALTER TABLE candidato_profiles
    ADD COLUMN linkedin_picture_url VARCHAR(512);
