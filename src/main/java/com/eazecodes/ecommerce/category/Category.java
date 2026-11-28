package com.eazecodes.ecommerce.category;
import jakarta.persistence.*;
@Entity public class Category { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id; @Column(nullable=false,unique=true) private String name; @Column(nullable=false,unique=true) private String slug; public Long getId(){return id;} public String getName(){return name;} public String getSlug(){return slug;} public void setName(String v){name=v;} public void setSlug(String v){slug=v;} }
