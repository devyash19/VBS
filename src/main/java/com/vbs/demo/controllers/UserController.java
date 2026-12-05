package com.vbs.demo.controllers;

import com.vbs.demo.dto.DisplayDto;
import com.vbs.demo.dto.LoginDto;
import com.vbs.demo.dto.UpdateDto;
import com.vbs.demo.models.History;
import com.vbs.demo.models.Transactions;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.HistoryRepo;
import com.vbs.demo.repositories.TransactionsRepo;
import com.vbs.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController   //declare manager
@CrossOrigin(origins = "*")  //cors error solving(frontend and backend can share data)
public class UserController {
    @Autowired  //(to create obj of interface)
    UserRepo userRepo;
    @Autowired
    HistoryRepo historyRepo;
    @Autowired
    TransactionsRepo transactionsRepo;

    @PostMapping("/register")  //post request mai request identify
    public String register(@RequestBody User user)
    {
        userRepo.save(user);
        return "Registration Successful";
    }

    @PostMapping("/login")  //post request mai login identify
    public String login(@RequestBody LoginDto u)
    {
        User user=userRepo.findByUsername(u.getUsername());  //obj user to store the data fetched
        if(user==null)
        {
            return "User not found";
        }
        if(!u.getPassword().equals(user.getPassword()))
        {
            return "Incorrect Password";
        }
        if(!u.getRole().equals(user.getRole()))
        {
            return "Role doesn't matched";
        }
        return String.valueOf(user.getId());
    }

    @GetMapping("/get-details/{id}")
    public DisplayDto display(@PathVariable int id)
    {
        User user=userRepo.findById(id).orElseThrow(()->new RuntimeException("User not found"));
        DisplayDto displayDto = new DisplayDto();
        displayDto.setUsername(user.getUsername());
        displayDto.setBalance(user.getBalance());
        return displayDto;
    }

    @PostMapping("/update")
    public String update(@RequestBody UpdateDto obj)
    {
        User u=userRepo.findById(obj.getId()).orElseThrow(()->new RuntimeException("User not found"));
        if(obj.getKey().equalsIgnoreCase("name"))
        {
            if(u.getName().equalsIgnoreCase(obj.getValue())) return "Identical Name can't be update";
            u.setName(obj.getValue());
        }
        if(obj.getKey().equalsIgnoreCase("password"))
        {
            if(u.getPassword().equals(obj.getValue()))return "Identical Password can't be update";
            u.setPassword(obj.getValue());
        }
        if(obj.getKey().equalsIgnoreCase("email"))
        {
            if(u.getEmail().equals(obj.getValue())) return "Identical Email can't be update";
            User p=userRepo.findByEmail(obj.getValue());
            if(p!=null) return "Email already exits";
            u.setEmail(obj.getValue());
        }
        userRepo.save(u);
        return "Successfully Updated";
    }

    @PostMapping("/add/{adminId}")
    public String addUser(@RequestBody User user,@PathVariable int adminId)
    {
        History h1 = new History();
        h1.setDescription("Admin "+adminId+" created user "+user.getUsername());
        historyRepo.save(h1);

        userRepo.save(user);

        Transactions t = new Transactions();
        t.setAmount(user.getBalance());
        t.setCurrBalance(user.getBalance());
        t.setDescription("Rs. "+user.getBalance()+" deposited Successfully");
        t.setUserId(user.getId());
        transactionsRepo.save(t);

        return "User added successfully";
    }

    @GetMapping("/users")
    public List<User> userList(@RequestParam String sortBy, @RequestParam String order)
    {
        Sort s;
        if(order.equalsIgnoreCase("desc"))
        {
            s= Sort.by(sortBy).descending();
        }
        else
        {
            s=Sort.by(sortBy);
        }
        return userRepo.findAllByRole("customer",s);
    }

    @GetMapping("/users/{keyword}")
    public List<User> search(@PathVariable String keyword) {
        return userRepo.findAllByRoleAndUsernameContainingIgnoreCase("customer", keyword);
    }

    @DeleteMapping("/delete-user/{userId}/admin/{adminId}")
    public  String del(@PathVariable int userId,@PathVariable int adminId)
    {
        User user=userRepo.findById(userId).orElseThrow(()->new RuntimeException("User not found"));
        if(user.getBalance()>0)
        {
            return "Please empty account to delete";
        }
        History h = new History();
        h.setDescription("Admin "+adminId+" deleted user "+user.getUsername());
        historyRepo.save(h);
        userRepo.delete(user);
        return "User deleted successfully";
    }
}
