package com.example.doigtdor.repositorie;

import com.example.doigtdor.entity.Menu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MenuRepository extends JpaRepository<Menu, Long> {
    
    List<Menu> findByActiveTrueOrderByDisplayOrderAsc();
    
    @Query("SELECT MAX(m.displayOrder) FROM Menu m")
    Integer findMaxDisplayOrder();
    
    List<Menu> findAllByOrderByDisplayOrderAsc();
}