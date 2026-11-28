package com.learning2.insurance.Controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.learning2.insurance.dto.ProductRequest;
import com.learning2.insurance.entity.Product;
import com.learning2.insurance.service.AuthService;
import com.learning2.insurance.service.ProductService;

@RestController
@RequestMapping ("/product")
public class ProductController {
    private ProductService ps;
    private AuthService as;

    public ProductController(ProductService ps, AuthService as) {
        this.ps = ps;
        this.as = as;
    }

    @PostMapping
    public void addProduct(@RequestBody Product product) {
        ps.addProduct(product, as.getCurrentEmployeeRole());
    }

    @GetMapping
    public List<Product> getProducts() {
        return ps.getProducts();
    }

    @GetMapping("/{id}")
    public Product getProductById(@PathVariable int id) {
        return ps.getProductById(id);
    }

    @DeleteMapping("/{id}")
    public void deleteProduct(@PathVariable int id) {
        ps.deleteProduct(id, as.getCurrentEmployeeRole());
    }

    @PutMapping ("/{id}")
    public void modifyProduct(@PathVariable int id, @RequestBody ProductRequest request) {
        ps.modifyProduct(id, request, as.getCurrentEmployeeRole());
    }

    @GetMapping("/active")
    public List<Product> getProductsIsActive() {
        return ps.getProductsSaleEndDateActive();
    }
    
}
