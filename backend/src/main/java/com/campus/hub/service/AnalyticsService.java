package com.campus.hub.service;

import com.campus.hub.dto.AnalyticsDto;
import com.campus.hub.entity.enums.ApplicationStatus;
import com.campus.hub.entity.enums.OpportunityStatus;
import com.campus.hub.entity.enums.UserRole;
import com.campus.hub.entity.enums.ReferralStatus;
import com.campus.hub.repository.*;
import com.campus.hub.security.AuthorizationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AnalyticsService {

    @Autowired private AuthorizationService authorization;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private OpportunityRepository opportunityRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired private ReferralRequestRepository referralRequestRepository;
    @Autowired private UserSkillRepository userSkillRepository;

    private static final java.util.List<ReferralStatus> GRANTED_REFERRAL_STATUSES =
            java.util.List.of(ReferralStatus.ACCEPTED, ReferralStatus.REFERRED, ReferralStatus.COMPLETED);

    public AnalyticsDto getStudentAnalytics(Long studentId) {
        authorization.requireSelfOrAdmin(studentId);
        AnalyticsDto dto = new AnalyticsDto();

        Long total = applicationRepository.countByStudentId(studentId);
        Long selected = applicationRepository.countByStudentIdAndCurrentStatus(studentId, ApplicationStatus.SELECTED);
        Long active = total - selected - applicationRepository.countByStudentIdAndCurrentStatus(studentId, ApplicationStatus.REJECTED);

        dto.setTotalApplications(total);
        dto.setActivePipelines(Math.max(0, active));
        dto.setSuccessRatePct(total > 0 ? ((double) selected / total) * 100 : 0.0);

        Map<String, Long> breakdown = new HashMap<>();
        for (ApplicationStatus status : ApplicationStatus.values()) {
            breakdown.put(status.name(), applicationRepository.countByStudentIdAndCurrentStatus(studentId, status));
        }
        dto.setStatusBreakdown(breakdown);
        dto.setReferralsRequested(referralRequestRepository.countByStudentId(studentId));
        dto.setReferralsGranted(referralRequestRepository.countByStudentIdAndStatusIn(studentId, GRANTED_REFERRAL_STATUSES));

        return dto;
    }

    public AnalyticsDto getAdminAnalytics() {
        authorization.requireAdmin();
        AnalyticsDto dto = new AnalyticsDto();

        dto.setTotalUsers(userRepository.count());
        dto.setTotalStudents(userRepository.countByRole(UserRole.STUDENT));
        dto.setTotalAlumni(userRepository.countByRole(UserRole.ALUMNI));
        dto.setTotalCompanies(companyRepository.count());
        dto.setTotalOpportunities(opportunityRepository.count());
        dto.setPendingVerifications((long) opportunityRepository.findByStatus(OpportunityStatus.PENDING_VERIFICATION).size());
        dto.setPendingCompanyVerifications(companyRepository.countByIsVerifiedFalse());
        dto.setActiveOpportunities(opportunityRepository.countByStatus(OpportunityStatus.PUBLISHED));
        dto.setTotalApplications(applicationRepository.count());
        dto.setTotalPlacements(applicationRepository.countByCurrentStatus(ApplicationStatus.SELECTED));
        dto.setReferralsGranted(referralRequestRepository.countByStatusIn(GRANTED_REFERRAL_STATUSES));

        Map<String, Long> skillsDist = new HashMap<>();
        userSkillRepository.findPopularSkills(org.springframework.data.domain.PageRequest.of(0, 10))
                .forEach(row -> skillsDist.put((String) row[0], (Long) row[1]));
        dto.setSkillDistribution(skillsDist);

        return dto;
    }
}
