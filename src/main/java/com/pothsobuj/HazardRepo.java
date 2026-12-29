package com.pothsobuj;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
public interface HazardRepo extends JpaRepository<Hazard, Long> { List<Hazard> findByResolvedFalseOrderByReportedAtDesc(); }
