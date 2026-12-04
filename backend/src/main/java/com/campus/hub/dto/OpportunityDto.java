package com.campus.hub.dto;

import com.campus.hub.entity.enums.ExperienceLevel;
import com.campus.hub.entity.enums.OpportunityStatus;
import com.campus.hub.entity.enums.OpportunityType;
import com.campus.hub.entity.enums.WorkMode;

import java.time.LocalDate;
import java.time.LocalDateTime;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class OpportunityDto {
    private Long id;
    private Long companyId;
    @Size(max = 100, message = "Company name must be at most 100 characters")
    private String companyName;
    private String companyLogoUrl;
    @NotBlank(message = "Opportunity title is required")
    @Size(max = 150, message = "Opportunity title must be at most 150 characters")
    private String title;
    @NotBlank(message = "Description is required")
    private String description;
    @NotNull(message = "Opportunity type is required")
    private OpportunityType opportunityType;
    @NotBlank(message = "Location is required")
    @Size(max = 100, message = "Location must be at most 100 characters")
    private String location;
    @NotNull(message = "Work mode is required")
    private WorkMode workMode;
    @NotNull(message = "Experience level is required")
    private ExperienceLevel experienceLevel;
    @Size(max = 100, message = "Salary range must be at most 100 characters")
    private String salaryRange;
    @NotNull(message = "Application deadline is required")
    @FutureOrPresent(message = "Application deadline cannot be in the past")
    private LocalDate deadline;
    private OpportunityStatus status;
    private Long createdByUserId;
    private String createdByUserName;
    private LocalDateTime createdAt;
    private Boolean isBookmarked = false;

    public OpportunityDto() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getCompanyId() { return companyId; }
    public void setCompanyId(Long companyId) { this.companyId = companyId; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getCompanyLogoUrl() { return companyLogoUrl; }
    public void setCompanyLogoUrl(String companyLogoUrl) { this.companyLogoUrl = companyLogoUrl; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public OpportunityType getOpportunityType() { return opportunityType; }
    public void setOpportunityType(OpportunityType opportunityType) { this.opportunityType = opportunityType; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public WorkMode getWorkMode() { return workMode; }
    public void setWorkMode(WorkMode workMode) { this.workMode = workMode; }

    public ExperienceLevel getExperienceLevel() { return experienceLevel; }
    public void setExperienceLevel(ExperienceLevel experienceLevel) { this.experienceLevel = experienceLevel; }

    public String getSalaryRange() { return salaryRange; }
    public void setSalaryRange(String salaryRange) { this.salaryRange = salaryRange; }

    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }

    public OpportunityStatus getStatus() { return status; }
    public void setStatus(OpportunityStatus status) { this.status = status; }

    public Long getCreatedByUserId() { return createdByUserId; }
    public void setCreatedByUserId(Long createdByUserId) { this.createdByUserId = createdByUserId; }

    public String getCreatedByUserName() { return createdByUserName; }
    public void setCreatedByUserName(String createdByUserName) { this.createdByUserName = createdByUserName; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public Boolean getIsBookmarked() { return isBookmarked; }
    public void setIsBookmarked(Boolean isBookmarked) { this.isBookmarked = isBookmarked; }
}
