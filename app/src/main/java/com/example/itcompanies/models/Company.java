package com.example.itcompanies.models;

public class Company {
    private int id;
    private String name;
    private String logo;
    private String services;
    private String phone;
    private String website;
    private String email;
    private String location;

    private int ownerId;  // id de l'utilisateur qui possède la fiche
    private String status;


    public Company() {
    }

    public Company(String name, String logo, String services, String phone,
                   String website, String email, String location, int ownerId, String status) {
        this.name = name;
        this.logo = logo;
        this.services = services;
        this.phone = phone;
        this.website = website;
        this.email = email;
        this.location = location;
        this.ownerId = ownerId;
        this.status = status;
    }


    public Company(int id, String name, String logo, String services, String phone,
                   String website, String email, String location) {
        this.id = id;
        this.name = name;
        this.logo = logo;
        this.services = services;
        this.phone = phone;
        this.website = website;
        this.email = email;
        this.location = location;
    }

    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLogo() {
        return logo;
    }

    public void setLogo(String logo) {
        this.logo = logo;
    }

    public String getServices() {
        return services;
    }

    public void setServices(String services) {
        this.services = services;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getWebsite() {
        return website;
    }

    public void setWebsite(String website) {
        this.website = website;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public int getOwnerId() { return ownerId; }
    public void setOwnerId(int ownerId) { this.ownerId = ownerId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }


}
