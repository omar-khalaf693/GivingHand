package com.g7_20236062_20236109_20236106_20236041_laila.service;

import com.g7_20236062_20236109_20236106_20236041_laila.model.Campaign;
import com.g7_20236062_20236109_20236106_20236041_laila.model.User;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.time.LocalDate;
import java.util.List;

@Stateless
public class UserService {
    @PersistenceContext(unitName = "PU")
    private EntityManager em;

    public User registerUser(User u)throws Exception{
        if (u.getEmail() == null || !u.getEmail().contains("@")) throw new Exception("email missing or invalid");
        if (u.getPassword() == null) throw new Exception("password is missing");
        if (u.getName() == null) throw new Exception("name is missing");
        if (u.getBirthday() == null || u.getBirthday().isAfter(LocalDate.now())) throw new Exception("birthday missing or invalid");
        if (u.getUserRole() == null) throw new Exception("Role is missing");
        long count = em.createQuery("select count(u) from User u where u.email = :email" , long.class)
                .setParameter("email" , u.getEmail())
                .getSingleResult();
        if (count > 0){
            throw new Exception("email already taken");
        }
        em.persist(u);
        return u;
    }
    public User Login(String email , String password){
        try {

            User u = em.createQuery("select u from User u where u.email = :email and u.password = :password",User.class)
                    .setParameter("email" , email)
                    .setParameter("password" , password)
                    .getSingleResult();
            return u;
        }
        catch (Exception e){
            return null;
        }
    }
    public User updateBio(Long Id , String newBio) throws Exception {
        User u = em.find(User.class , Id);
        if (u == null){
            throw new Exception("user not found");
        }
        if (newBio != null){
            u.setBio(newBio);
        }
        em.merge(u);
        return u;

    }
    public User updateName(Long Id , String newName) throws Exception {
        User u = em.find(User.class , Id);
        if (u == null){
            throw new Exception("user not found");
        }
        if (newName != null){
            u.setName(newName);
        }
        em.merge(u);
        return u;

    }
}
