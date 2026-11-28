package com.thisanecommerce.repository;

import com.thisanecommerce.entity.Banner;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BannerRepository extends JpaRepository<Banner, Long> {
    List<Banner> findByActiveTrueOrderByDisplayOrderAsc();
    List<Banner> findByPlacementAndActiveTrueOrderByDisplayOrderAsc(String placement);
}