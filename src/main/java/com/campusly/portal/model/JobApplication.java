package com.campusly.portal.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="applications", uniqueConstraints=@UniqueConstraint(columnNames={"student_id","job_id"}))
public class JobApplication {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="student_id") private PlacementUser student;
    @ManyToOne(optional=false) @JoinColumn(name="job_id") private JobPost job;
    @Column(nullable=false) private String status;
    @Column(length=500) private String screeningNote;
    @Column(nullable=false,updatable=false) private Instant appliedAt=Instant.now();
    public Long getId(){return id;} public PlacementUser getStudent(){return student;} public void setStudent(PlacementUser v){student=v;}
    public JobPost getJob(){return job;} public void setJob(JobPost v){job=v;} public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public String getScreeningNote(){return screeningNote;} public void setScreeningNote(String v){screeningNote=v;} public Instant getAppliedAt(){return appliedAt;}
}
