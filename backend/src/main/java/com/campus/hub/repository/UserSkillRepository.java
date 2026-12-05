package com.campus.hub.repository;

import com.campus.hub.entity.UserSkill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

@Repository
public interface UserSkillRepository extends JpaRepository<UserSkill, Long> {
    List<UserSkill> findByUserId(Long userId);
    void deleteByUserIdAndSkillId(Long userId, Long skillId);

    @Query("SELECT us.skill.name, COUNT(us.id) FROM UserSkill us GROUP BY us.skill.name ORDER BY COUNT(us.id) DESC")
    List<Object[]> findPopularSkills(Pageable pageable);
}
