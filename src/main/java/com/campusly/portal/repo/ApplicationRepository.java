package com.campusly.portal.repo;
import com.campusly.portal.model.JobApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface ApplicationRepository extends JpaRepository<JobApplication,Long>{ Optional<JobApplication> findByStudentIdAndJobId(Long studentId,Long jobId); List<JobApplication> findByStudentIdOrderByAppliedAtDesc(Long studentId); List<JobApplication> findByJobIdOrderByAppliedAtDesc(Long jobId); }
