package com.campusly.portal.model;

import jakarta.persistence.*;

@Entity @Table(name="student_profiles")
public class StudentProfile {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @OneToOne(optional=false) @JoinColumn(name="user_id", unique=true) private PlacementUser user;
    private Double cgpa; private Integer backlogs; private String branch; private Integer graduationYear;
    private String projectLinks; private String resumePath;
    public Long getId(){return id;} public PlacementUser getUser(){return user;} public void setUser(PlacementUser v){user=v;}
    public Double getCgpa(){return cgpa;} public void setCgpa(Double v){cgpa=v;}
    public Integer getBacklogs(){return backlogs;} public void setBacklogs(Integer v){backlogs=v;}
    public String getBranch(){return branch;} public void setBranch(String v){branch=v;}
    public Integer getGraduationYear(){return graduationYear;} public void setGraduationYear(Integer v){graduationYear=v;}
    public String getProjectLinks(){return projectLinks;} public void setProjectLinks(String v){projectLinks=v;}
    public String getResumePath(){return resumePath;} public void setResumePath(String v){resumePath=v;}
}
