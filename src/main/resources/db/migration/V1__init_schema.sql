-- =============================================================================
-- Polar Science Outreach Portal (SIH26063) - Initial Database Schema
-- Database: PostgreSQL 15+ with uuid-ossp and pgvector extensions
-- =============================================================================

-- Enable required extensions
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "vector";

-- -----------------------------------------------------------------------------
-- 1. USERS TABLE
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    email VARCHAR(255) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL DEFAULT 'PUBLIC',
    institution VARCHAR(255),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_users_role ON users(role);

-- -----------------------------------------------------------------------------
-- 2. TAGS TABLE
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS tags (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(100) NOT NULL UNIQUE,
    slug VARCHAR(100) NOT NULL UNIQUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_tags_slug ON tags(slug);

-- -----------------------------------------------------------------------------
-- 3. EXPEDITIONS TABLE
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS expeditions (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    slug VARCHAR(150) NOT NULL UNIQUE,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    summary VARCHAR(500),
    region VARCHAR(50) NOT NULL,
    start_date DATE,
    end_date DATE,
    status VARCHAR(50) NOT NULL DEFAULT 'PLANNED',
    cover_image_url VARCHAR(1024),
    leader_id UUID REFERENCES users(id) ON DELETE SET NULL,
    created_by UUID REFERENCES users(id) ON DELETE SET NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_expeditions_slug ON expeditions(slug);
CREATE INDEX IF NOT EXISTS idx_expeditions_region ON expeditions(region);
CREATE INDEX IF NOT EXISTS idx_expeditions_status ON expeditions(status);
CREATE INDEX IF NOT EXISTS idx_expeditions_leader ON expeditions(leader_id);

-- -----------------------------------------------------------------------------
-- 4. MEDIA TABLE
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS media (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    title VARCHAR(255) NOT NULL,
    description TEXT,
    type VARCHAR(50) NOT NULL,
    file_url VARCHAR(1024) NOT NULL,
    thumbnail_url VARCHAR(1024),
    file_size BIGINT,
    mime_type VARCHAR(100),
    location_lat DOUBLE PRECISION,
    location_lng DOUBLE PRECISION,
    captured_at TIMESTAMPTZ,
    expedition_id UUID REFERENCES expeditions(id) ON DELETE CASCADE,
    uploaded_by UUID REFERENCES users(id) ON DELETE SET NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_media_type ON media(type);
CREATE INDEX IF NOT EXISTS idx_media_expedition_id ON media(expedition_id);
CREATE INDEX IF NOT EXISTS idx_media_uploaded_by ON media(uploaded_by);

-- Join table: media_tags
CREATE TABLE IF NOT EXISTS media_tags (
    media_id UUID NOT NULL REFERENCES media(id) ON DELETE CASCADE,
    tag_id UUID NOT NULL REFERENCES tags(id) ON DELETE CASCADE,
    PRIMARY KEY (media_id, tag_id)
);

-- -----------------------------------------------------------------------------
-- 5. PUBLICATIONS TABLE
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS publications (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    title VARCHAR(500) NOT NULL,
    abstract_text TEXT,
    journal VARCHAR(255),
    doi VARCHAR(150),
    pdf_url VARCHAR(1024),
    published_date DATE,
    expedition_id UUID REFERENCES expeditions(id) ON DELETE SET NULL,
    created_by UUID REFERENCES users(id) ON DELETE SET NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_publications_doi ON publications(doi);
CREATE INDEX IF NOT EXISTS idx_publications_expedition ON publications(expedition_id);
CREATE INDEX IF NOT EXISTS idx_publications_published_date ON publications(published_date);

-- Publication authors list table
CREATE TABLE IF NOT EXISTS publication_authors (
    publication_id UUID NOT NULL REFERENCES publications(id) ON DELETE CASCADE,
    author_name VARCHAR(255) NOT NULL,
    author_order INT NOT NULL DEFAULT 0,
    PRIMARY KEY (publication_id, author_order)
);

-- Join table: publication_tags
CREATE TABLE IF NOT EXISTS publication_tags (
    publication_id UUID NOT NULL REFERENCES publications(id) ON DELETE CASCADE,
    tag_id UUID NOT NULL REFERENCES tags(id) ON DELETE CASCADE,
    PRIMARY KEY (publication_id, tag_id)
);

-- -----------------------------------------------------------------------------
-- 6. DATASETS TABLE
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS datasets (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    title VARCHAR(255) NOT NULL,
    description TEXT,
    format VARCHAR(50) NOT NULL,
    file_url VARCHAR(1024) NOT NULL,
    file_size BIGINT,
    download_count INT NOT NULL DEFAULT 0,
    doi VARCHAR(150),
    license VARCHAR(100) NOT NULL DEFAULT 'CC-BY-4.0',
    expedition_id UUID REFERENCES expeditions(id) ON DELETE SET NULL,
    created_by UUID REFERENCES users(id) ON DELETE SET NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_datasets_format ON datasets(format);
CREATE INDEX IF NOT EXISTS idx_datasets_expedition ON datasets(expedition_id);
CREATE INDEX IF NOT EXISTS idx_datasets_doi ON datasets(doi);

-- Join table: dataset_tags
CREATE TABLE IF NOT EXISTS dataset_tags (
    dataset_id UUID NOT NULL REFERENCES datasets(id) ON DELETE CASCADE,
    tag_id UUID NOT NULL REFERENCES tags(id) ON DELETE CASCADE,
    PRIMARY KEY (dataset_id, tag_id)
);

-- -----------------------------------------------------------------------------
-- 7. GENERATED_CONTENT TABLE
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS generated_content (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    source_type VARCHAR(50) NOT NULL,
    source_id UUID,
    platform VARCHAR(50) NOT NULL,
    content_text TEXT NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'DRAFT',
    approved_by UUID REFERENCES users(id) ON DELETE SET NULL,
    scheduled_at TIMESTAMPTZ,
    published_at TIMESTAMPTZ,
    created_by UUID REFERENCES users(id) ON DELETE SET NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_generated_content_status ON generated_content(status);
CREATE INDEX IF NOT EXISTS idx_generated_content_platform ON generated_content(platform);
CREATE INDEX IF NOT EXISTS idx_generated_content_source ON generated_content(source_type, source_id);

-- Generated content media URLs collection table
CREATE TABLE IF NOT EXISTS content_media_urls (
    content_id UUID NOT NULL REFERENCES generated_content(id) ON DELETE CASCADE,
    media_url VARCHAR(1024) NOT NULL,
    media_order INT NOT NULL DEFAULT 0,
    PRIMARY KEY (content_id, media_order)
);

-- -----------------------------------------------------------------------------
-- 8. ACTIVITY_LOGS TABLE
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS activity_logs (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID REFERENCES users(id) ON DELETE SET NULL,
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(100),
    entity_id UUID,
    details TEXT,
    ip_address VARCHAR(45),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_activity_logs_user_id ON activity_logs(user_id);
CREATE INDEX IF NOT EXISTS idx_activity_logs_action ON activity_logs(action);
CREATE INDEX IF NOT EXISTS idx_activity_logs_created_at ON activity_logs(created_at);
CREATE INDEX IF NOT EXISTS idx_activity_logs_entity ON activity_logs(entity_type, entity_id);

-- -----------------------------------------------------------------------------
-- 9. SCIENTIFIC_EMBEDDINGS TABLE (AI / Vector Search)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS scientific_embeddings (
    id VARCHAR(150) PRIMARY KEY,
    source_type VARCHAR(50) NOT NULL,
    source_id UUID,
    title VARCHAR(500),
    content TEXT NOT NULL,
    metadata TEXT,
    embedding vector(768),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_scientific_embeddings_source ON scientific_embeddings(source_type, source_id);

-- HNSW Vector Cosine Similarity Index
CREATE INDEX IF NOT EXISTS idx_scientific_embeddings_hnsw 
    ON scientific_embeddings USING hnsw (embedding vector_cosine_ops);
