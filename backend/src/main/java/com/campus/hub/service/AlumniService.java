package com.campus.hub.service;

import com.campus.hub.dto.AlumniProfileDto;
import com.campus.hub.entity.AlumniProfile;
import com.campus.hub.entity.User;
import com.campus.hub.entity.UserSkill;
import com.campus.hub.entity.Skill;
import com.campus.hub.exception.ResourceNotFoundException;
import com.campus.hub.repository.AlumniProfileRepository;
import com.campus.hub.repository.UserRepository;
import com.campus.hub.repository.UserSkillRepository;
import com.campus.hub.repository.SkillRepository;
import com.campus.hub.security.AuthorizationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AlumniService {

    @Autowired
    private AlumniProfileRepository alumniProfileRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserSkillRepository userSkillRepository;
    @Autowired private SkillRepository skillRepository;
    @org.springframework.beans.factory.annotation.Autowired private AuthorizationService authorization;

    public AlumniProfileDto getProfileByUserId(Long userId) {
        AlumniProfile profile = alumniProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Alumni profile not found for user id: " + userId));
        return mapToDto(profile);
    }

    public List<AlumniProfileDto> getAllAlumni(String company) {
        List<AlumniProfile> alumniList = alumniProfileRepository.searchAlumni(company);
        return alumniList.stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Transactional
    public AlumniProfileDto updateProfile(Long userId, AlumniProfileDto updateDto) {
        authorization.requireSelfOrAdmin(userId);
        AlumniProfile profile = alumniProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Alumni profile not found for user id: " + userId));

        User user = profile.getUser();
        if (updateDto.getFirstName() != null) user.setFirstName(updateDto.getFirstName());
        if (updateDto.getLastName() != null) user.setLastName(updateDto.getLastName());
        if (updateDto.getAvatarUrl() != null) user.setAvatarUrl(updateDto.getAvatarUrl());
        userRepository.save(user);

        if (updateDto.getCurrentCompany() != null) {
            String company = updateDto.getCurrentCompany().trim();
            if (company.isBlank() || company.length() > 100)
                throw new com.campus.hub.exception.BadRequestException("Company name must contain 1 to 100 characters");
            profile.setCurrentCompany(company);
        }
        if (updateDto.getDesignation() != null) {
            String designation = updateDto.getDesignation().trim();
            if (designation.isBlank() || designation.length() > 100)
                throw new com.campus.hub.exception.BadRequestException("Designation must contain 1 to 100 characters");
            profile.setDesignation(designation);
        }
        if (updateDto.getTotalExperienceYears() != null) {
            if (updateDto.getTotalExperienceYears() < 0 || updateDto.getTotalExperienceYears() > 70)
                throw new com.campus.hub.exception.BadRequestException("Experience must be between 0 and 70 years");
            profile.setTotalExperienceYears(updateDto.getTotalExperienceYears());
        }
        if (updateDto.getGraduationYear() != null) {
            int year = updateDto.getGraduationYear();
            if (year < 1950 || year > java.time.Year.now().getValue() + 10)
                throw new com.campus.hub.exception.BadRequestException("Graduation year is invalid");
            profile.setGraduationYear(year);
        }
        if (updateDto.getLinkedinUrl() != null) {
            validateWebUrl(updateDto.getLinkedinUrl());
            profile.setLinkedinUrl(updateDto.getLinkedinUrl().isBlank() ? null : updateDto.getLinkedinUrl().trim());
        }
        if (updateDto.getBio() != null) {
            if (updateDto.getBio().length() > 10000)
                throw new com.campus.hub.exception.BadRequestException("Bio must be at most 10000 characters");
            profile.setBio(updateDto.getBio());
        }
        if (updateDto.getIsAcceptingReferrals() != null) profile.setIsAcceptingReferrals(updateDto.getIsAcceptingReferrals());

        if (updateDto.getSkills() != null) {
            if (updateDto.getSkills().size() > 50)
                throw new com.campus.hub.exception.BadRequestException("At most 50 skills may be saved");
            userSkillRepository.deleteAll(userSkillRepository.findByUserId(userId));
            java.util.Set<String> seen = new java.util.HashSet<>();
            for (String rawName : updateDto.getSkills()) {
                if (rawName == null || rawName.isBlank()) continue;
                String name = rawName.trim();
                if (name.length() > 50) throw new com.campus.hub.exception.BadRequestException("Skill names may not exceed 50 characters");
                if (!seen.add(name.toLowerCase(java.util.Locale.ROOT))) continue;
                Skill skill = skillRepository.findByName(name).orElseGet(() -> {
                    Skill created = new Skill();
                    created.setName(name);
                    created.setCategory("General");
                    return skillRepository.save(created);
                });
                UserSkill userSkill = new UserSkill();
                userSkill.setUser(user);
                userSkill.setSkill(skill);
                userSkill.setProficiencyLevel("INTERMEDIATE");
                userSkillRepository.save(userSkill);
            }
        }

        AlumniProfile saved = alumniProfileRepository.save(profile);
        return mapToDto(saved);
    }

    private AlumniProfileDto mapToDto(AlumniProfile profile) {
        AlumniProfileDto dto = new AlumniProfileDto();
        dto.setId(profile.getId());
        dto.setUserId(profile.getUser().getId());
        dto.setEmail(profile.getUser().getEmail());
        dto.setFirstName(profile.getUser().getFirstName());
        dto.setLastName(profile.getUser().getLastName());
        dto.setAvatarUrl(profile.getUser().getAvatarUrl());
        
        if (profile.getCompany() != null) {
            dto.setCompanyId(profile.getCompany().getId());
            dto.setCompanyLogoUrl(profile.getCompany().getLogoUrl());
        }
        
        dto.setCurrentCompany(profile.getCurrentCompany());
        dto.setDesignation(profile.getDesignation());
        dto.setTotalExperienceYears(profile.getTotalExperienceYears());
        dto.setGraduationYear(profile.getGraduationYear());
        dto.setLinkedinUrl(profile.getLinkedinUrl());
        dto.setBio(profile.getBio());
        dto.setReferralSlotsAvailable(profile.getReferralSlotsAvailable());
        dto.setIsAcceptingReferrals(profile.getIsAcceptingReferrals());

        List<UserSkill> userSkills = userSkillRepository.findByUserId(profile.getUser().getId());
        dto.setSkills(userSkills.stream().map(s -> s.getSkill().getName()).collect(Collectors.toList()));

        return dto;
    }

    private void validateWebUrl(String value) {
        if (value == null || value.isBlank()) return;
        try {
            java.net.URI uri = java.net.URI.create(value.trim());
            String scheme = uri.getScheme();
            if (uri.getHost() == null || !("https".equalsIgnoreCase(scheme) || "http".equalsIgnoreCase(scheme)))
                throw new IllegalArgumentException();
        } catch (IllegalArgumentException ex) {
            throw new com.campus.hub.exception.BadRequestException("LinkedIn URL must be an HTTP or HTTPS URL");
        }
    }
}
