package com.campusly.portal.repo;
import com.campusly.portal.model.JobPost;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface JobRepository extends JpaRepository<JobPost,Long>{ List<JobPost> findByActiveTrueOrderByCreatedAtDesc(); List<JobPost> findByRecruiterIdOrderByCreatedAtDesc(Long recruiterId); }
