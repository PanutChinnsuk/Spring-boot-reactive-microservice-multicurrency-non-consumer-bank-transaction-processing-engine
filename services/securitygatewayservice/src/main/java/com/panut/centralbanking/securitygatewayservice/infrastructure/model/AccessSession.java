package com.panut.centralbanking.securitygatewayservice.infrastructure.model;

import com.panut.centralbanking.appR2dbccore.persistence.UUIDBasedStringEntity;
import com.panut.centralbanking.appR2dbccore.persistence.VersionedUUIDStringEntity;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Table("security_access_sessions")
@NoArgsConstructor
@Getter
public class AccessSession extends VersionedUUIDStringEntity {
    @Column("user_id")
    private String userId;

    @Column("revoked")
    private Boolean revoked;

    @Column("expires_at")
    private LocalDateTime expiresAt;

    @Column("created_at")
    private LocalDateTime createdAt;


    @Builder
    public AccessSession(String userId,
                         LocalDateTime expiresAt) {
        this.userId = userId;
        this.expiresAt = expiresAt;

        this.revoked = false;
        setInsert();
    }
}
