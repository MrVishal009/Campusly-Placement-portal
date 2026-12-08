package com.campusly.portal.web;

import com.campusly.portal.model.*;
import com.campusly.portal.repo.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@RestController @RequestMapping("/api/v1")
public class PortalController {
 private final UserRepository users; private final StudentProfileRepository profiles; private final JobRepository jobs;
 private final ApplicationRepository applications; private final InterviewRepository interviews; private final SimpMessagingTemplate messaging;
 public PortalController(UserRepository u,StudentProfileRepository p,JobRepository j,ApplicationRepository a,InterviewRepository i,SimpMessagingTemplate m){users=u;profiles=p;jobs=j;applications=a;interviews=i;messaging=m;}
 private PlacementUser current(Authentication auth){return users.findByEmailIgnoreCase(auth.getName()).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED));}
 private Map<String,Object> jobView(JobPost j){return Map.of("id",j.getId(),"company",j.getCompany(),"title",j.getTitle(),"description",Objects.toString(j.getDescription(),""),"location",Objects.toString(j.getLocation(),""),"ctc",Objects.toString(j.getCtc(),""),"minCgpa",Objects.toString(j.getMinCgpa(),""),"maxBacklogs",Objects.toString(j.getMaxBacklogs(),""),"allowedBranches",Objects.toString(j.getAllowedBranches(),""),"createdAt",j.getCreatedAt());}
 private Map<String,Object> applicationView(JobApplication a){return Map.of("id",a.getId(),"job",jobView(a.getJob()),"status",a.getStatus(),"screeningNote",Objects.toString(a.getScreeningNote(),""),"appliedAt",a.getAppliedAt());}
 public record JobRequest(@NotBlank String company,@NotBlank String title,String description,String location,String ctc,@DecimalMin("0.0") @DecimalMax("10.0") Double minCgpa,@Min(0) Integer maxBacklogs,String allowedBranches){}
 @GetMapping("/jobs") public List<Map<String,Object>> listJobs(Authentication auth){PlacementUser user=current(auth);List<JobPost> all=jobs.findByActiveTrueOrderByCreatedAtDesc();
  if(user.getRole()!=Role.STUDENT)return all.stream().map(this::jobView).toList();
  StudentProfile p=profiles.findByUserId(user.getId()).orElse(null);if(p==null)return List.of();
  return all.stream().filter(j->eligible(p,j)).map(this::jobView).toList();
 }
 @PostMapping("/jobs") @ResponseStatus(HttpStatus.CREATED) public Map<String,Object> createJob(@Valid @RequestBody JobRequest r,Authentication auth){PlacementUser user=current(auth);if(user.getRole()!=Role.RECRUITER&&user.getRole()!=Role.ADMIN)throw new ResponseStatusException(HttpStatus.FORBIDDEN);
  JobPost j=new JobPost();j.setRecruiter(user);j.setCompany(r.company().trim());j.setTitle(r.title().trim());j.setDescription(r.description());j.setLocation(r.location());j.setCtc(r.ctc());j.setMinCgpa(r.minCgpa());j.setMaxBacklogs(r.maxBacklogs());j.setAllowedBranches(r.allowedBranches());return jobView(jobs.save(j));}
 @PostMapping("/applications/apply/{jobId}") @ResponseStatus(HttpStatus.CREATED) public Map<String,Object> apply(@PathVariable Long jobId,Authentication auth){PlacementUser student=current(auth);if(student.getRole()!=Role.STUDENT)throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Only students can apply");
  JobPost job=jobs.findById(jobId).filter(JobPost::isActive).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Drive not found"));
  if(applications.findByStudentIdAndJobId(student.getId(),jobId).isPresent())throw new ResponseStatusException(HttpStatus.CONFLICT,"Already applied to this drive");
  StudentProfile profile=profiles.findByUserId(student.getId()).orElseThrow(()->new ResponseStatusException(HttpStatus.BAD_REQUEST,"Complete your student profile first"));
  boolean qualifies=eligible(profile,job);JobApplication a=new JobApplication();a.setStudent(student);a.setJob(job);a.setStatus(qualifies?"SHORTLISTED":"DISQUALIFIED");a.setScreeningNote(qualifies?"Meets the published eligibility criteria":"Does not meet one or more published eligibility criteria");a=applications.save(a);
  messaging.convertAndSendToUser(student.getEmail(),"/queue/notifications",Map.of("type","APPLICATION_STATUS","applicationId",a.getId(),"status",a.getStatus(),"jobTitle",job.getTitle()));return applicationView(a);
 }
 @GetMapping("/applications/mine") public List<Map<String,Object>> myApplications(Authentication auth){PlacementUser u=current(auth);if(u.getRole()!=Role.STUDENT)throw new ResponseStatusException(HttpStatus.FORBIDDEN);return applications.findByStudentIdOrderByAppliedAtDesc(u.getId()).stream().map(this::applicationView).toList();}
 @GetMapping("/jobs/{jobId}/applications") public List<Map<String,Object>> jobApplications(@PathVariable Long jobId,Authentication auth){PlacementUser viewer=current(auth);JobPost job=jobs.findById(jobId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));if(viewer.getRole()!=Role.ADMIN&&(viewer.getRole()!=Role.RECRUITER||!Objects.equals(job.getRecruiter().getId(),viewer.getId())))throw new ResponseStatusException(HttpStatus.FORBIDDEN);return applications.findByJobIdOrderByAppliedAtDesc(jobId).stream().map(a->{var view=new LinkedHashMap<>(applicationView(a));view.put("student",Map.of("id",a.getStudent().getId(),"name",a.getStudent().getFullName(),"email",a.getStudent().getEmail()));return view;}).toList();}
 @PatchMapping("/applications/{id}/status") public Map<String,Object> updateStatus(@PathVariable Long id,@RequestBody Map<String,String> body,Authentication auth){PlacementUser actor=current(auth);JobApplication a=applications.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));if(actor.getRole()!=Role.ADMIN&&(actor.getRole()!=Role.RECRUITER||!Objects.equals(a.getJob().getRecruiter().getId(),actor.getId())))throw new ResponseStatusException(HttpStatus.FORBIDDEN);String status=body.getOrDefault("status","").toUpperCase(Locale.ROOT);if(!Set.of("SHORTLISTED","REJECTED","SELECTED").contains(status))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Unsupported application status");a.setStatus(status);a=applications.save(a);messaging.convertAndSendToUser(a.getStudent().getEmail(),"/queue/notifications",Map.of("type","APPLICATION_STATUS","applicationId",a.getId(),"status",status,"jobTitle",a.getJob().getTitle()));return applicationView(a);}
 public record InterviewRequest(@NotNull Long jobId,@NotNull Long studentId,@NotNull Instant slotTime,@NotBlank String interviewType,String meetingLink){}
 @PostMapping("/interviews/schedule") @ResponseStatus(HttpStatus.CREATED) public Map<String,Object> schedule(@Valid @RequestBody InterviewRequest r,Authentication auth){PlacementUser actor=current(auth);if(actor.getRole()!=Role.RECRUITER&&actor.getRole()!=Role.ADMIN)throw new ResponseStatusException(HttpStatus.FORBIDDEN);JobPost job=jobs.findById(r.jobId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));if(actor.getRole()!=Role.ADMIN&&!Objects.equals(job.getRecruiter().getId(),actor.getId()))throw new ResponseStatusException(HttpStatus.FORBIDDEN);PlacementUser student=users.findById(r.studentId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));JobApplication app=applications.findByStudentIdAndJobId(student.getId(),job.getId()).orElseThrow(()->new ResponseStatusException(HttpStatus.BAD_REQUEST,"Student has not applied to this drive"));if(app.getStatus().equals("DISQUALIFIED")||app.getStatus().equals("REJECTED"))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Cannot schedule an ineligible or rejected application");if(!r.slotTime().isAfter(Instant.now()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Interview slot must be in the future");
  InterviewSchedule s=new InterviewSchedule();s.setJob(job);s.setStudent(student);s.setCreatedBy(actor);s.setSlotTime(r.slotTime());s.setInterviewType(r.interviewType());s.setMeetingLink(r.meetingLink());s=interviews.save(s);app.setStatus("INTERVIEW_SCHEDULED");applications.save(app);var view=interviewView(s);messaging.convertAndSendToUser(student.getEmail(),"/queue/notifications",Map.of("type","INTERVIEW_SCHEDULED","interview",view));return view;
 }
 private Map<String,Object> interviewView(InterviewSchedule s){return Map.of("id",s.getId(),"job",jobView(s.getJob()),"slotTime",s.getSlotTime(),"meetingLink",Objects.toString(s.getMeetingLink(),""),"interviewType",s.getInterviewType(),"status",s.getStatus());}
 @GetMapping("/interviews/mine") public List<Map<String,Object>> myInterviews(Authentication auth){PlacementUser u=current(auth);if(u.getRole()!=Role.STUDENT)throw new ResponseStatusException(HttpStatus.FORBIDDEN);return interviews.findByStudentIdOrderBySlotTimeAsc(u.getId()).stream().map(this::interviewView).toList();}
 private boolean eligible(StudentProfile p,JobPost j){if(j.getMinCgpa()!=null&&(p.getCgpa()==null||p.getCgpa()<j.getMinCgpa()))return false;if(j.getMaxBacklogs()!=null&&(p.getBacklogs()==null||p.getBacklogs()>j.getMaxBacklogs()))return false;if(j.getAllowedBranches()!=null&&!j.getAllowedBranches().isBlank()){Set<String> branches=Arrays.stream(j.getAllowedBranches().split(",")).map(s->s.trim().toLowerCase(Locale.ROOT)).collect(Collectors.toSet());if(p.getBranch()==null||!branches.contains(p.getBranch().trim().toLowerCase(Locale.ROOT)))return false;}return true;}
}
