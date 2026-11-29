package com.learning2.insurance.Controller;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;

import com.learning2.insurance.config.JwtUtil;
import com.learning2.insurance.entity.Customer;
import com.learning2.insurance.entity.LocalAccount;
import com.learning2.insurance.exception.BadRequestException;
import com.learning2.insurance.service.LocalAccountService;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;



@RestController 
public class CustomerAuthController {
    private JwtUtil ju;
    private LocalAccountService las;
    private PasswordEncoder pe;

    private final String LOGINTYPE = "LOCAL";

    public CustomerAuthController(JwtUtil ju, LocalAccountService las, PasswordEncoder pe) {
        this.ju = ju;
        this.las = las;
        this.pe = pe;
    }

    public String GenerateToken(String accountName, String loginType) {
        return ju.GenerateCustomerToken(accountName, loginType);
    }    

    @PostMapping("/customer/login")
    public String login(@RequestBody LocalAccount account) {
        List<LocalAccount> localAccountList = las.getAllLocalAccount();
        for (LocalAccount la : localAccountList) {
            if (la.getAccountName().equals(account.getAccountName())) {
                if (pe.matches((account.getPassword()),la.getPassword())) {
                    return GenerateToken(la.getAccountName(), LOGINTYPE);
                } else {
                    throw new BadRequestException("wrong password");    
                }
            } 
        }
        throw new BadRequestException("not exist Id");
    }    
   
}


    

