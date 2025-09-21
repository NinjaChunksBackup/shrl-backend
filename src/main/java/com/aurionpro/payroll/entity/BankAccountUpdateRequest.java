package com.aurionpro.payroll.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "bank_account_update_requests")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BankAccountUpdateRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Column(name = "new_bank_details_encrypted", nullable = false, columnDefinition = "TEXT")
    private String newBankDetailsEncrypted;

    @Column(name = "proof_document_url", nullable = false)
    private String proofDocumentUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "workflow_status")
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    private WorkflowStatus status;

    @Column(name = "requested_at", nullable = false)
    private OffsetDateTime requestedAt;

    @Column(name = "reviewed_by_user_id")
    private UUID reviewedByUserId;

    @Column(name = "reviewed_at")
    private OffsetDateTime reviewedAt;

    @Column(name = "rejection_reason")
    private String rejectionReason;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BankAccountUpdateRequest that = (BankAccountUpdateRequest) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "BankAccountUpdateRequest{" +
                "id=" + id +
                ", status=" + status +
                ", employeeId=" + (employee != null ? employee.getId() : null) +
                '}';
    }
}