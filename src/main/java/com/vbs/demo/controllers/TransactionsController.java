package com.vbs.demo.controllers;


import com.vbs.demo.dto.TransactionsDto;
import com.vbs.demo.dto.TransferDto;
import com.vbs.demo.models.Transactions;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.TransactionsRepo;
import com.vbs.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins ="*")
public class TransactionsController {    //manager
    @Autowired
    UserRepo userRepo;
    @Autowired
    TransactionsRepo transactionsRepo;
    @PostMapping("/deposit")
    public String deposit(@RequestBody TransactionsDto obj)
    {
        User user=userRepo.findById(obj.getId()).orElseThrow(()->new RuntimeException("User not found"));
        double newBalance=user.getBalance()+ obj.getAmount();
        user.setBalance(newBalance);
        userRepo.save(user);
        Transactions t = new Transactions();
        t.setAmount(obj.getAmount());
        t.setCurrBalance(newBalance);
        t.setDescription("Rs. "+obj.getAmount()+" deposited Successfully");
        t.setUserId(obj.getId());
        transactionsRepo.save(t);
        return "Deposit Successfully";
    }
    @PostMapping("/withdraw")
    public String withdraw(@RequestBody TransactionsDto obj)
    {
        User user=userRepo.findById(obj.getId()).orElseThrow(()->new RuntimeException("User not found"));
        double newBalance=user.getBalance()-obj.getAmount();
        if(newBalance<0)
        {
            return "Insufficient balance";
        }
        user.setBalance(newBalance);
        userRepo.save(user);
        Transactions t = new Transactions();
        t.setAmount(obj.getAmount());
        t.setCurrBalance(newBalance);
        t.setDescription("Rs. "+obj.getAmount()+" withdrawn Successfully");
        t.setUserId(obj.getId());
        transactionsRepo.save(t);
        return "Withdraw Successfully";
    }
    @PostMapping("/transfer")
    public String transfer(@RequestBody TransferDto obj)
    {
        User s=userRepo.findById(obj.getId()).orElseThrow(()-> new RuntimeException("User not found"));
        User r=userRepo.findByUsername(obj.getUsername());
        if(r==null) return "User not found";
        if(obj.getAmount()<1) return "Invalid Amount";
        if(r.getId()==s.getId()) return "Invalid transaction";
        double sBalance=s.getBalance()- obj.getAmount();
        if(sBalance<0) return "Insufficient Balance";
        s.setBalance(sBalance);
        r.setBalance(r.getBalance()+obj.getAmount());
        userRepo.save(s);
        userRepo.save(r);
        Transactions t1 = new Transactions();
        Transactions t2 = new Transactions();
        t1.setAmount(obj.getAmount());
        t1.setCurrBalance(sBalance);
        t1.setDescription("Rs. "+obj.getAmount()+" sent to "+r.getUsername());
        t1.setUserId(s.getId());
        t2.setAmount(obj.getAmount());
        t2.setCurrBalance(r.getBalance());
        t2.setDescription("Rs. "+obj.getAmount()+" received from "+s.getUsername());
        t2.setUserId(obj.getId());
        transactionsRepo.save(t1);
        transactionsRepo.save(t2);
        return "Successfully completed transfer";
    }
    @GetMapping("/passbook/{id}")
    public List<Transactions> getPassbook(@PathVariable int id)
    {
        return transactionsRepo.findAllByUserId(id);
    }
}
