package com.example.doigtdor.controller;

import com.example.doigtdor.entity.Chef;
import com.example.doigtdor.service.ChefService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/chefs")
@CrossOrigin(origins = "http://localhost:4200")
public class ChefController {
    
    @Autowired
    private ChefService chefService;
    
    @GetMapping
    public List<Chef> getAllChefs() {
        return chefService.getAllChefs();
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Chef> getChefById(@PathVariable("id") Long id) {
        Optional<Chef> chef = chefService.getChefById(id);
        return chef.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public Chef createChef(@RequestBody Chef chef) {
        return chefService.saveChef(chef);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Chef> updateChef(@PathVariable("id") Long id, @RequestBody Chef chefDetails) {
        Optional<Chef> chef = chefService.getChefById(id);
        if (chef.isPresent()) {
            Chef existingChef = chef.get();
            existingChef.setName(chefDetails.getName());
            existingChef.setImage(chefDetails.getImage());
            existingChef.setDescription(chefDetails.getDescription());
            existingChef.setMoreInfo(chefDetails.getMoreInfo());
            return ResponseEntity.ok(chefService.saveChef(existingChef));
        }
        return ResponseEntity.notFound().build();
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteChef(@PathVariable("id") Long id) {
        chefService.deleteChef(id);
        return ResponseEntity.ok().build();
    }
}