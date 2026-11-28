package com.learning2.insurance.Controller;

import org.springframework.web.bind.annotation.RestController;

import com.learning2.insurance.entity.Payment;
import com.learning2.insurance.service.PaymentService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

@RestController 
@RequestMapping ("/payment")
public class PaymentController {
    private PaymentService ps;

    public PaymentController(PaymentService ps) {
        this.ps = ps;
    }

    @PostMapping
    public void addPayment(@RequestBody Payment payment) {
        ps.addPayment(payment);
    }

    @GetMapping("/{id}")
    public Payment getPaymentById(@PathVariable int id) {
        return ps.getPayment(id);
    }

    @GetMapping
    public List<Payment> getPayments() {
        return ps.getAllPayments();
    }

    @PutMapping("/{id}")
    public void modifyPaymentById(@PathVariable int id, @RequestBody Payment payment) {
        ps.modifyPayment(id, payment);   
    }

    @DeleteMapping ("/{id}")
    public void deletePaymentById(@PathVariable int id) {
        ps.deletePayment(id);
    }
}
