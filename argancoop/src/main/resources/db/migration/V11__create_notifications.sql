CREATE TABLE notifications (
    id UUID PRIMARY KEY ,
    type VARCHAR(30) NOT NULL,
    titre VARCHAR(200) NOT NULL,
    message TEXT,
    destinataire_id UUID REFERENCES users(id),
    lue BOOLEAN NOT NULL DEFAULT FALSE,
    lien VARCHAR(200),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_notifications_destinataire ON notifications(destinataire_id);
CREATE INDEX idx_notifications_lue ON notifications(lue);
CREATE INDEX idx_notifications_created ON notifications(created_at);
