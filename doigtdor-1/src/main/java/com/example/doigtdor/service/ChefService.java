package com.example.doigtdor.service;

import com.example.doigtdor.entity.Chef;
import com.example.doigtdor.repositorie.ChefRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class ChefService {
    
    @Autowired
    private ChefRepository chefRepository;
    
    public List<Chef> getAllChefs() {
        return chefRepository.findAll();
    }
    
    public Optional<Chef> getChefById(Long id) {
        return chefRepository.findById(id);
    }
    
    public Chef saveChef(Chef chef) {
        return chefRepository.save(chef);
    }
    
    public void deleteChef(Long id) {
        chefRepository.deleteById(id);
    }
}