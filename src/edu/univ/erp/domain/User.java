package edu.univ.erp.domain;

public class User{
    private String userId;
    private String username;
    private String role;
    private String passwordHash;
    private String status;
    private String lastLogin;

    public User(String userId, String username, String role, String passwordHash, String status, String lastLogin){
        this.userId = userId;
        this.username = username;
        this.role = role;
        this.passwordHash = passwordHash;
        this.status = status;
        this.lastLogin = lastLogin;
    }

    public String getUserId(){
        return userId;
    } 
    public String getUsername(){
        return username;
    }
    public String getRole(){
        return role;
    }
    public String getPasswordHash(){ 
        return passwordHash; 
    }
    public String getStatus(){
        return status;
    }
    public String getLastLogin(){ 
        return lastLogin; 
    }


    public void setUserId(String userId){
        this.userId = userId;
    }
    public void setUsername(String username){
        this.username = username;
    }
    public void setRole(String role){
        this.role = role;
    }
    public void setStatus(String status){
        this.status = status;
    }
    public void setPasswordHash(String passwordHash){
        this.passwordHash = passwordHash;
    }
}