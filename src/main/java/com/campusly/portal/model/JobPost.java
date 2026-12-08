package com.campusly.portal.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="job_posts")
public class JobPost {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) private PlacementUser recruiter;
    @Column(nullable=false) private String company; @Column(nullable=false) private String title;
    @Column(length=2000) private String description; private String location; private String ctc;
    private Double minCgpa; private Integer maxBacklogs; private String allowedBranches;
    @Column(nullable=false) private boolean active=true; @Column(nullable=false,updatable=false) private Instant createdAt=Instant.now();
    public Long getId(){return id;} public PlacementUser getRecruiter(){return recruiter;} public void setRecruiter(PlacementUser v){recruiter=v;}
    public String getCompany(){return company;} public void setCompany(String v){company=v;} public String getTitle(){return title;} public void setTitle(String v){title=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;} public String getLocation(){return location;} public void setLocation(String v){location=v;}
    public String getCtc(){return ctc;} public void setCtc(String v){ctc=v;} public Double getMinCgpa(){return minCgpa;} public void setMinCgpa(Double v){minCgpa=v;}
    public Integer getMaxBacklogs(){return maxBacklogs;} public void setMaxBacklogs(Integer v){maxBacklogs=v;} public String getAllowedBranches(){return allowedBranches;} public void setAllowedBranches(String v){allowedBranches=v;}
    public boolean isActive(){return active;} public void setActive(boolean v){active=v;} public Instant getCreatedAt(){return createdAt;}
}
