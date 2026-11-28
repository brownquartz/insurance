package com.learning2.insurance.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.learning2.insurance.Repository.PaymentRepository;
import com.learning2.insurance.entity.Payment;
import com.learning2.insurance.exception.NotFoundException;

@Service 
public class PaymentService {
    private PaymentRepository pr;

    public PaymentService(PaymentRepository pr) {
        this.pr = pr;
    }

    public void addPayment(Payment payment){
        pr.save(payment);
    }

    public Payment getPayment(int id) {
        Optional<Payment> p = pr.findById(id);
        return p.orElseThrow(() -> new NotFoundException("payment not exist"));
    }

    public List<Payment> getAllPayments() {
        return pr.findAll();
    }
    
    public void modifyPayment(int id, Payment payment) {
        Payment before = getPayment(id);
        if (payment.getToPayAmount() != null)
            before.setToPayAmount(payment.getToPayAmount());
        if (payment.getPaidAmount() != null)
            before.setPaidAmount(payment.getPaidAmount());
        if (payment.getPaymentDate() != null)
            before.setPaymentDate(payment.getPaymentDate());
        if (payment.getActuallyPaidDate() != null)
            before.setActuallyPaidDate(payment.getActuallyPaidDate());
        if (payment.getInsurance() != null)
            before.setInsurance(payment.getInsurance());
        pr.save(before);
    }

    public void deletePayment(int id) {
        pr.deleteById(id);
    }

    public List<Payment> getAllPaymentsByInsuranceId(Integer insuranceId){
        return pr.getAllPaymentsByInsuranceId(insuranceId);
    }
}
