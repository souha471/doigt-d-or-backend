package com.example.doigtdor.service;

import com.example.doigtdor.entity.Menu;
import com.example.doigtdor.repositorie.MenuRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MenuService {

    @Autowired
    private MenuRepository menuRepository;

    public List<Menu> getAllActiveMenus() {
        return menuRepository.findByActiveTrueOrderByDisplayOrderAsc();
    }

    public List<Menu> getAllMenus() {
        return menuRepository.findAllByOrderByDisplayOrderAsc();
    }

    public Optional<Menu> getMenuById(Long id) {
        return menuRepository.findById(id);
    }

    public Menu createMenu(Menu menu) {
        if (menu.getDisplayOrder() == null) {
            Integer maxOrder = menuRepository.findMaxDisplayOrder();
            menu.setDisplayOrder(maxOrder != null ? maxOrder + 1 : 1);
        }
        return menuRepository.save(menu);
    }

    public Menu updateMenu(Long id, Menu menuDetails) {
        Optional<Menu> optionalMenu = menuRepository.findById(id);
        if (optionalMenu.isPresent()) {
            Menu menu = optionalMenu.get();
            menu.setImageUrl(menuDetails.getImageUrl());
            menu.setTitle(menuDetails.getTitle());
            menu.setDisplayOrder(menuDetails.getDisplayOrder());
            menu.setActive(menuDetails.getActive());
            return menuRepository.save(menu);
        }
        return null;
    }

    public boolean deleteMenu(Long id) {
        Optional<Menu> optionalMenu = menuRepository.findById(id);
        if (optionalMenu.isPresent()) {
            menuRepository.delete(optionalMenu.get());
            return true;
        }
        return false;
    }

    public Menu updateMenuOrder(Long id, Integer displayOrder) {
        Optional<Menu> optionalMenu = menuRepository.findById(id);
        if (optionalMenu.isPresent()) {
            Menu menu = optionalMenu.get();
            menu.setDisplayOrder(displayOrder);
            return menuRepository.save(menu);
        }
        return null;
    }
}