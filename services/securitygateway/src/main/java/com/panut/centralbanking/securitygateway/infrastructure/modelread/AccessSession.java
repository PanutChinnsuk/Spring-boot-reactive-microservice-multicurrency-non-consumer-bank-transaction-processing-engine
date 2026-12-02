package com.panut.centralbanking.securitygateway.infrastructure.modelread;

import com.panut.centralbanking.appR2dbccore.persistence.VersionedUUIDStringEntity;
import com.panut.centralbanking.appcore.exceptions.Unauthorized;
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

    public AccessSession validated(final String comparingUserId,
                         final Long comparingVersion) {
        var userIdMatched = this.userId.equals(comparingUserId);
        var versionMatched = this.getVersion().equals(comparingVersion);
        var expired = !this.expiresAt.isAfter(LocalDateTime.now());

        if (!userIdMatched || !versionMatched || expired)
            throw new Unauthorized("Invalid access.");


        return this;
    }
}
