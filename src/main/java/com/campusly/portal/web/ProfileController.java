package com.campusly.portal.web;

import com.campusly.portal.model.*;
import com.campusly.portal.repo.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.nio.file.*;
import java.util.*;

@RestController @RequestMapping("/api/v1/profile")
public class ProfileController {
 private final UserRepository users; private final StudentProfileRepository profiles; private final Path uploadRoot;
 public ProfileController(UserRepository users,StudentProfileRepository profiles,@Value("${app.uploads}") String uploadDir){this.users=users;this.profiles=profiles;this.uploadRoot=Path.of(uploadDir).toAbsolutePath().normalize();}
 public record ProfileRequest(@NotBlank @Size(max=100) String fullName,@DecimalMin("0.0") @DecimalMax("10.0") Double cgpa,@Min(0) Integer backlogs,@Size(max=100) String branch,@Min(2000) @Max(2100) Integer graduationYear,@Size(max=1000) String projectLinks){}
 @GetMapping public Map<String,Object> get(Authentication auth){PlacementUser u=account(auth);StudentProfile p=profiles.findByUserId(u.getId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Student profile not found"));return view(u,p);}
 @PutMapping public Map<String,Object> update(@Valid @RequestBody ProfileRequest r,Authentication auth){PlacementUser u=account(auth);u.setFullName(r.fullName().trim());users.save(u);StudentProfile p=profiles.findByUserId(u.getId()).orElseGet(()->{StudentProfile n=new StudentProfile();n.setUser(u);return n;});p.setCgpa(r.cgpa());p.setBacklogs(r.backlogs());p.setBranch(r.branch());p.setGraduationYear(r.graduationYear());p.setProjectLinks(r.projectLinks());return view(u,profiles.save(p));}
 @PostMapping(value="/resume",consumes=MediaType.MULTIPART_FORM_DATA_VALUE) public Map<String,Object> upload(@RequestParam("file") MultipartFile file,Authentication auth){PlacementUser u=account(auth);if(file.isEmpty()||file.getSize()>5*1024*1024)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Resume must be a non-empty PDF under 5 MB");String name=Objects.toString(file.getOriginalFilename(),"").toLowerCase(Locale.ROOT);if(!name.endsWith(".pdf")||!MediaType.APPLICATION_PDF_VALUE.equalsIgnoreCase(file.getContentType()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Only PDF resumes are accepted");
  try{byte[] signature=file.getInputStream().readNBytes(5);if(!Arrays.equals(signature,new byte[]{'%', 'P', 'D', 'F', '-'}))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"File is not a valid PDF");Files.createDirectories(uploadRoot);String stored=UUID.randomUUID()+".pdf";file.transferTo(uploadRoot.resolve(stored));StudentProfile p=profiles.findByUserId(u.getId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));p.setResumePath(stored);profiles.save(p);return Map.of("message","Resume uploaded","fileName",name);}catch(ResponseStatusException e){throw e;}catch(Exception e){throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,"Could not store resume");}}
 @GetMapping("/resume") public ResponseEntity<Resource> download(Authentication auth){PlacementUser u=account(auth);StudentProfile p=profiles.findByUserId(u.getId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));if(p.getResumePath()==null)throw new ResponseStatusException(HttpStatus.NOT_FOUND,"No resume uploaded");Path file=uploadRoot.resolve(p.getResumePath()).normalize();if(!file.startsWith(uploadRoot)||!Files.exists(file))throw new ResponseStatusException(HttpStatus.NOT_FOUND);return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF).header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=resume.pdf").body(new FileSystemResource(file));}
 private PlacementUser account(Authentication a){PlacementUser u=users.findByEmailIgnoreCase(a.getName()).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED));if(u.getRole()!=Role.STUDENT)throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Student account required");return u;}
 private Map<String,Object> view(PlacementUser u,StudentProfile p){Map<String,Object> m=new LinkedHashMap<>();m.put("id",u.getId());m.put("fullName",u.getFullName());m.put("email",u.getEmail());m.put("cgpa",p.getCgpa());m.put("backlogs",p.getBacklogs());m.put("branch",p.getBranch());m.put("graduationYear",p.getGraduationYear());m.put("projectLinks",p.getProjectLinks());m.put("resumeUploaded",p.getResumePath()!=null);return m;}
}
