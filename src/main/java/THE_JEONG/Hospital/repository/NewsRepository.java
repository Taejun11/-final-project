package THE_JEONG.Hospital.repository;

import THE_JEONG.Hospital.entity.News;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NewsRepository extends JpaRepository<News, Long> {
} 