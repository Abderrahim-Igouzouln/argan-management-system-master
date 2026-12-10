package ma.argancoop.modules.notifications.data.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "notifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(length = 30, nullable = false)
    private String type;

    @Column(length = 200, nullable = false)
    private String titre;

    @Column(columnDefinition = "TEXT")
    private String message;

    @Column(name = "destinataire_id")
    private UUID destinataireId;

    @Column(nullable = false)
    private boolean lue;

    @Column(length = 200)
    private String lien;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
