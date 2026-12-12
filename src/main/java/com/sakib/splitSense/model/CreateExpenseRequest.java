package com.sakib.splitSense.model;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;
public class CreateExpenseRequest {

    @NotNull(message = "groupId is required")
    private Long groupId;

    @NotBlank(message = "description is required")
    @Size(max = 255, message = "description must be under 255 characters")
    private String description;

    @NotNull(message = "amount is required")
    @DecimalMin(value = "0.01", message = "amount must be greater than 0")
    private BigDecimal amount;

    @NotNull(message = "paidById is required")
    private Long paidById;

    // getters and setters
    public Long getGroupId() { return groupId; }
    public void setGroupId(Long groupId) { this.groupId = groupId; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public Long getPaidById() { return paidById; }
    public void setPaidById(Long paidById) { this.paidById = paidById; }
    // optional: who shares this expense (null = everyone)
    private List<Long> participantIds;

    public List<Long> getParticipantIds() { return participantIds; }
    public void setParticipantIds(List<Long> participantIds) { this.participantIds = participantIds; }
}