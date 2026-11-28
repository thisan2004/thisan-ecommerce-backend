package com.thisanecommerce.repository;

import com.thisanecommerce.entity.HomepageSection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface HomepageSectionRepository extends JpaRepository<HomepageSection, Long> {
    List<HomepageSection> findByVisibleTrueOrderByDisplayOrderAsc();
    Optional<HomepageSection> findBySectionKey(String sectionKey);
}