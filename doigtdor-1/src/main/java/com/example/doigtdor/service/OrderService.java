package com.example.doigtdor.service;

import com.example.doigtdor.entity.*;
import com.example.doigtdor.repositorie.OrderRepository;
import com.example.doigtdor.repositorie.RecipeRepository;
import com.example.doigtdor.repositorie.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class OrderService {
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private RecipeRepository recipeRepository;
    
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }
    
    public List<Order> getOrdersByUser(Long userId) {
        return orderRepository.findByUserId(userId);
    }
    
    public List<Order> getOrdersByStatus(String status) {
        return orderRepository.findByStatus(status);
    }
    
    public Optional<Order> getOrderById(Long id) {
        return orderRepository.findById(id);
    }
    
    @Transactional
    public Order createOrder(Long userId, Order order, List<OrderItem> items) {
        // Validation des paramètres
        if (userId == null) {
            throw new RuntimeException("User ID cannot be null");
        }
        
        if (order == null) {
            throw new RuntimeException("Order cannot be null");
        }
        
        if (items == null || items.isEmpty()) {
            throw new RuntimeException("Order items cannot be null or empty");
        }
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
        
        order.setUser(user);
        order.setTotalAmount(0.0);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus("PENDING");
        
        // Réinitialiser la liste des items
        order.getItems().clear();
        
        // Calculer le total et ajouter les items
        for (OrderItem item : items) {
            // Validation de l'item
            if (item == null) {
                throw new RuntimeException("Order item cannot be null");
            }
            
            if (item.getRecipe() == null || item.getRecipe().getId() == null) {
                throw new RuntimeException("Recipe ID cannot be null for OrderItem");
            }
            
            if (item.getQuantity() == null || item.getQuantity() <= 0) {
                throw new RuntimeException("Quantity must be greater than 0 for OrderItem");
            }

            // Récupération de la recette complète par ID
            Recipe recipe = recipeRepository.findById(item.getRecipe().getId())
                .orElseThrow(() -> new RuntimeException("Recipe not found with id: " + item.getRecipe().getId()));

            // Vérifier que le prix de la recette n'est pas null
            if (recipe.getPrice() == null) {
                throw new RuntimeException("Recipe price cannot be null for recipe id: " + recipe.getId());
            }

            // Créer un nouvel OrderItem
            OrderItem newItem = new OrderItem();
            newItem.setRecipe(recipe);
            newItem.setQuantity(item.getQuantity());
            newItem.setPrice(recipe.getPrice());
            
            // Ajouter l'item à la commande
            order.addItem(newItem);
            
            // Calculer le sous-total
            Double itemSubtotal = newItem.getPrice() * newItem.getQuantity();
            order.setTotalAmount(order.getTotalAmount() + itemSubtotal);
            
            System.out.println("Item ajouté - Recette: " + recipe.getTitle() + 
                             ", Quantité: " + newItem.getQuantity() + 
                             ", Prix: " + newItem.getPrice() + 
                             ", Sous-total: " + itemSubtotal);
        }
        
        System.out.println("Montant total de la commande: " + order.getTotalAmount());
        
        return orderRepository.save(order);
    }
    
    public Order updateOrderStatus(Long id, String status) {
        if (status == null || status.trim().isEmpty()) {
            throw new RuntimeException("Status cannot be null or empty");
        }
        
        Order order = orderRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Order not found with id: " + id));
        
        order.setStatus(status);
        return orderRepository.save(order);
    }
    
    public void deleteOrder(Long id) {
        if (!orderRepository.existsById(id)) {
            throw new RuntimeException("Order not found with id: " + id);
        }
        orderRepository.deleteById(id);
    }
}