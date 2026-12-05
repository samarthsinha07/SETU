package com.campus.hub.service;

import com.campus.hub.dto.StudentProfileDto;
import com.campus.hub.entity.StudentProfile;
import com.campus.hub.entity.User;
import com.campus.hub.entity.UserSkill;
import com.campus.hub.entity.Skill;
import com.campus.hub.entity.Resume;
import com.campus.hub.exception.ResourceNotFoundException;
import com.campus.hub.repository.StudentProfileRepository;
import com.campus.hub.repository.UserRepository;
import com.campus.hub.repository.UserSkillRepository;
import com.campus.hub.repository.SkillRepository;
import com.campus.hub.repository.ResumeRepository;
import com.campus.hub.security.AuthorizationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class StudentService {

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserSkillRepository userSkillRepository;
    @Autowired private SkillRepository skillRepository;
    @Autowired private ResumeRepository resumeRepository;
    @Autowired private AuthorizationService authorization;

    public StudentProfileDto getProfileByUserId(Long userId) {
        authorization.requireSelfOrAdmin(userId);
        StudentProfile profile = studentProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for user id: " + userId));
        return mapToDto(profile);
    }

    @Transactional
    public StudentProfileDto updateProfile(Long userId, StudentProfileDto updateDto) {
        authorization.requireSelfOrAdmin(userId);
        validateWebUrl(updateDto.getGithubUrl(), "GitHub URL");
        validateWebUrl(updateDto.getLinkedinUrl(), "LinkedIn URL");
        validateWebUrl(updateDto.getPortfolioUrl(), "Portfolio URL");
        validateWebUrl(updateDto.getResumeUrl(), "Resume URL");
        StudentProfile profile = studentProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for user id: " + userId));

        User user = profile.getUser();
        if (updateDto.getFirstName() != null) user.setFirstName(updateDto.getFirstName());
        if (updateDto.getLastName() != null) user.setLastName(updateDto.getLastName());
        if (updateDto.getPhone() != null) user.setPhone(updateDto.getPhone());
        if (updateDto.getAvatarUrl() != null) user.setAvatarUrl(updateDto.getAvatarUrl());
        userRepository.save(user);

        if (updateDto.getMajor() != null) profile.setMajor(updateDto.getMajor());
        if (updateDto.getGraduationYear() != null) profile.setGraduationYear(updateDto.getGraduationYear());
        if (updateDto.getGpa() != null) {
            if (updateDto.getGpa().signum() < 0 || updateDto.getGpa().compareTo(new java.math.BigDecimal("4.00")) > 0)
                throw new com.campus.hub.exception.BadRequestException("GPA must be between 0.00 and 4.00");
            profile.setGpa(updateDto.getGpa());
        }
        if (updateDto.getBio() != null) profile.setBio(updateDto.getBio());
        if (updateDto.getGithubUrl() != null) profile.setGithubUrl(updateDto.getGithubUrl());
        if (updateDto.getLinkedinUrl() != null) profile.setLinkedinUrl(updateDto.getLinkedinUrl());
        if (updateDto.getPortfolioUrl() != null) profile.setPortfolioUrl(updateDto.getPortfolioUrl());
        if (updateDto.getResumeUrl() != null) profile.setResumeUrl(updateDto.getResumeUrl());

        if (updateDto.getUserSkills() != null || updateDto.getSkills() != null) {
            List<StudentProfileDto.UserSkillDto> requested = updateDto.getUserSkills();
            if (requested == null) {
                requested = updateDto.getSkills().stream().map(name -> {
                    StudentProfileDto.UserSkillDto skillDto = new StudentProfileDto.UserSkillDto();
                    skillDto.setSkillName(name);
                    skillDto.setProficiency("INTERMEDIATE");
                    return skillDto;
                }).toList();
            }
            if (requested.size() > 50) throw new com.campus.hub.exception.BadRequestException("At most 50 skills may be saved");
            userSkillRepository.deleteAll(userSkillRepository.findByUserId(userId));
            java.util.Set<String> seen = new java.util.HashSet<>();
            for (StudentProfileDto.UserSkillDto skillDto : requested) {
                if (skillDto == null || skillDto.getSkillName() == null || skillDto.getSkillName().isBlank()) continue;
                String name = skillDto.getSkillName().trim();
                if (name.length() > 50) throw new com.campus.hub.exception.BadRequestException("Skill names may not exceed 50 characters");
                if (!seen.add(name.toLowerCase(java.util.Locale.ROOT))) continue;
                String proficiency = skillDto.getProficiency() == null ? "INTERMEDIATE" : skillDto.getProficiency().trim().toUpperCase(java.util.Locale.ROOT);
                if (!java.util.Set.of("BEGINNER", "INTERMEDIATE", "ADVANCED", "EXPERT").contains(proficiency))
                    throw new com.campus.hub.exception.BadRequestException("Invalid skill proficiency level");
                Skill skill = skillRepository.findByName(name).orElseGet(() -> {
                    Skill created = new Skill();
                    created.setName(name);
                    created.setCategory("General");
                    return skillRepository.save(created);
                });
                UserSkill userSkill = new UserSkill();
                userSkill.setUser(user);
                userSkill.setSkill(skill);
                userSkill.setProficiencyLevel(proficiency);
                userSkillRepository.save(userSkill);
            }
        }

        if (updateDto.getResumes() != null) {
            if (updateDto.getResumes().size() > 10) throw new com.campus.hub.exception.BadRequestException("At most 10 resumes may be saved");
            resumeRepository.deleteByUserId(userId);
            boolean primaryAssigned = false;
            for (StudentProfileDto.ResumeDto resumeDto : updateDto.getResumes()) {
                if (resumeDto == null || resumeDto.getTitle() == null || resumeDto.getTitle().isBlank()
                        || resumeDto.getResumeUrl() == null || resumeDto.getResumeUrl().isBlank()) continue;
                String title = resumeDto.getTitle().trim();
                String url = resumeDto.getResumeUrl().trim();
                if (title.length() > 100 || url.length() > 500) throw new com.campus.hub.exception.BadRequestException("Resume title or URL is too long");
                validateWebUrl(url, "Resume URL");
                Resume resume = new Resume();
                resume.setUser(user);
                resume.setTitle(title);
                resume.setFileUrl(url);
                boolean primary = Boolean.TRUE.equals(resumeDto.getIsPrimary()) && !primaryAssigned;
                resume.setIsPrimary(primary);
                primaryAssigned |= primary;
                resumeRepository.save(resume);
            }
            if (!primaryAssigned) {
                List<Resume> savedResumes = resumeRepository.findByUserId(userId);
                if (!savedResumes.isEmpty()) {
                    savedResumes.get(0).setIsPrimary(true);
                    resumeRepository.save(savedResumes.get(0));
                }
            }
            profile.setResumeUrl(resumeRepository.findByUserIdAndIsPrimaryTrue(userId).map(Resume::getFileUrl).orElse(null));
        }

        // Calculate Profile Completion %
        int pct = calculateCompletionPercentage(profile, user);
        profile.setProfileCompletionPct(pct);

        StudentProfile saved = studentProfileRepository.save(profile);
        return mapToDto(saved);
    }

    private int calculateCompletionPercentage(StudentProfile profile, User user) {
        int count = 0;
        int total = 8;
        if (user.getFirstName() != null && !user.getFirstName().isBlank()) count++;
        if (profile.getMajor() != null && !profile.getMajor().isBlank()) count++;
        if (profile.getGraduationYear() != null) count++;
        if (profile.getGpa() != null) count++;
        if (profile.getBio() != null && !profile.getBio().isBlank()) count++;
        if (profile.getLinkedinUrl() != null && !profile.getLinkedinUrl().isBlank()) count++;
        if (profile.getGithubUrl() != null && !profile.getGithubUrl().isBlank()) count++;
        if (profile.getResumeUrl() != null && !profile.getResumeUrl().isBlank()) count++;

        return (int) Math.round(((double) count / total) * 100);
    }

    private void validateWebUrl(String value, String field) {
        if (value == null || value.isBlank()) return;
        try {
            java.net.URI uri = java.net.URI.create(value.trim());
            String scheme = uri.getScheme();
            if (uri.getHost() == null || !("https".equalsIgnoreCase(scheme) || "http".equalsIgnoreCase(scheme)))
                throw new IllegalArgumentException();
        } catch (IllegalArgumentException ex) {
            throw new com.campus.hub.exception.BadRequestException(field + " must be an HTTP or HTTPS URL");
        }
    }

    private StudentProfileDto mapToDto(StudentProfile profile) {
        StudentProfileDto dto = new StudentProfileDto();
        dto.setId(profile.getId());
        dto.setUserId(profile.getUser().getId());
        dto.setEmail(profile.getUser().getEmail());
        dto.setFirstName(profile.getUser().getFirstName());
        dto.setLastName(profile.getUser().getLastName());
        dto.setAvatarUrl(profile.getUser().getAvatarUrl());
        dto.setPhone(profile.getUser().getPhone());
        dto.setMajor(profile.getMajor());
        dto.setGraduationYear(profile.getGraduationYear());
        dto.setGpa(profile.getGpa());
        dto.setBio(profile.getBio());
        dto.setGithubUrl(profile.getGithubUrl());
        dto.setLinkedinUrl(profile.getLinkedinUrl());
        dto.setPortfolioUrl(profile.getPortfolioUrl());
        dto.setResumeUrl(profile.getResumeUrl());
        dto.setProfileCompletionPct(profile.getProfileCompletionPct());

        List<UserSkill> userSkills = userSkillRepository.findByUserId(profile.getUser().getId());
        dto.setSkills(userSkills.stream().map(s -> s.getSkill().getName()).collect(Collectors.toList()));
        dto.setUserSkills(userSkills.stream().map(s -> {
            StudentProfileDto.UserSkillDto skillDto = new StudentProfileDto.UserSkillDto();
            skillDto.setSkillName(s.getSkill().getName());
            skillDto.setProficiency(s.getProficiencyLevel());
            return skillDto;
        }).collect(Collectors.toList()));
        dto.setResumes(resumeRepository.findByUserId(profile.getUser().getId()).stream().map(r -> {
            StudentProfileDto.ResumeDto resumeDto = new StudentProfileDto.ResumeDto();
            resumeDto.setId(r.getId());
            resumeDto.setTitle(r.getTitle());
            resumeDto.setResumeUrl(r.getFileUrl());
            resumeDto.setIsPrimary(r.getIsPrimary());
            return resumeDto;
        }).collect(Collectors.toList()));

        return dto;
    }
}
