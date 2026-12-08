package com.campusly.portal.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="interview_schedules")
public class InterviewSchedule {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) private JobPost job;
    @ManyToOne(optional=false) private PlacementUser student;
    @ManyToOne(optional=false) private PlacementUser createdBy;
    @Column(nullable=false) private Instant slotTime;
    private String meetingLink; @Column(nullable=false) private String interviewType;
    @Column(nullable=false) private String status="SCHEDULED";
    public Long getId(){return id;} public JobPost getJob(){return job;} public void setJob(JobPost v){job=v;}
    public PlacementUser getStudent(){return student;} public void setStudent(PlacementUser v){student=v;}
    public PlacementUser getCreatedBy(){return createdBy;} public void setCreatedBy(PlacementUser v){createdBy=v;}
    public Instant getSlotTime(){return slotTime;} public void setSlotTime(Instant v){slotTime=v;}
    public String getMeetingLink(){return meetingLink;} public void setMeetingLink(String v){meetingLink=v;}
    public String getInterviewType(){return interviewType;} public void setInterviewType(String v){interviewType=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
}
