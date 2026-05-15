-- V5: Add project ownership after projects are already in use.

ALTER TABLE projects ADD COLUMN owner_id UUID;

UPDATE projects p
SET owner_id = (
    SELECT tm.user_id
    FROM team_members tm
    WHERE tm.team_id = p.team_id
    ORDER BY CASE WHEN tm.role = 'ADMIN' THEN 0 ELSE 1 END, tm.joined_at
    LIMIT 1
)
WHERE owner_id IS NULL;

ALTER TABLE projects ALTER COLUMN owner_id SET NOT NULL;
ALTER TABLE projects ADD CONSTRAINT fk_projects_owner FOREIGN KEY (owner_id) REFERENCES users(id);

CREATE INDEX idx_projects_owner_id ON projects(owner_id);
