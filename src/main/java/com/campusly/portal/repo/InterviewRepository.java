package com.campusly.portal.repo;
import com.campusly.portal.model.InterviewSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface InterviewRepository extends JpaRepository<InterviewSchedule,Long>{ List<InterviewSchedule> findByStudentIdOrderBySlotTimeAsc(Long studentId); }
