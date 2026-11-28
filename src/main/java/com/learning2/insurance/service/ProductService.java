package com.learning2.insurance.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.learning2.insurance.Repository.ProductRepository;
import com.learning2.insurance.dto.ProductRequest;
import com.learning2.insurance.entity.Product;
import com.learning2.insurance.enums.EmployeeRole;
import com.learning2.insurance.exception.BadRequestException;
import com.learning2.insurance.exception.NotFoundException;

@Service 
public class ProductService {
    private ProductRepository pr;

    public ProductService(ProductRepository pr) {
        this.pr = pr;
    }

    public void addProduct(Product product, EmployeeRole role) {
        if (role.canManageProduct()) {
            if (product.getPaymentCycleByMonths() == null || product.getPaymentCycleByMonths() < 1)
                throw new BadRequestException("납입 주기가 부적절합니다. 현재 설정치:" + product.getPaymentCycleByMonths());
            pr.save(product);
            return;
        }
        throw new BadRequestException("권한이 부적절합니다");
    }
    
    public List<Product> getProducts() {
        return pr.findAll();
    }

    public List<Product> getProductsSaleEndDateActive() {
        return pr.findBySaleEndDateActive(LocalDate.now());
    }

    public Product getProductById(Integer id) {
        Optional<Product> product = pr.findById(id);
        return product.orElseThrow(() -> new NotFoundException("product err"));
    }

    public void modifyProduct(int id, ProductRequest request, EmployeeRole role) {
        if (role.canManageProduct()) {
            Product before = getProductById(id);

            if (request.getPaymentCycleByMonths() != null && request.getPaymentCycleByMonths() > 0) 
                before.setPaymentCycleByMonths(request.getPaymentCycleByMonths());    
            else if (request.getPaymentCycleByMonths() != null && request.getPaymentCycleByMonths() < 1)
                throw new BadRequestException("납입 주기가 부적절합니다. 현재 설정치:" + request.getPaymentCycleByMonths());

            if (request.getName() != null)
                before.setName(request.getName());
            if (request.getEligibleMinAge() != null)
                before.setEligibleMinAge(request.getEligibleMinAge());
            if (request.getSaleEndDate() != null)
                before.setSaleEndDate(request.getSaleEndDate());
            pr.save(before);
            return;
        }
        throw new BadRequestException("권한이 부적절합니다");
    }

    public void deleteProduct(int id, EmployeeRole role) {
        if (role.canManageProduct()) {
            pr.deleteById(id);
            return;
        }
        throw new BadRequestException("권한이 부적절합니다");
    }

}
