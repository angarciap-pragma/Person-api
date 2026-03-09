-- Crea la tabla principal de personas.
CREATE TABLE IF NOT EXISTS persons (
    -- Crea la llave primaria autoincremental.
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    -- Crea la columna de email de persona.
    email VARCHAR(120) NOT NULL,
    -- Crea columna normalizada para búsquedas case-insensitive.
    normalized_email VARCHAR(120) NOT NULL,
    -- Crea columna con ids de bootcamps inscritos (CSV).
    enrolled_bootcamp_ids VARCHAR(255) NOT NULL,
    -- Crea restriccion de unicidad por email normalizado.
    CONSTRAINT uk_persons_normalized_email UNIQUE (normalized_email)
);
