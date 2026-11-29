package Maven.taskmaster_api_8.infra.out.persistence.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import Maven.taskmaster_api_8.infra.out.persistence.entity.ProjectEntity;

public interface ProjectRepository extends JpaRepository<ProjectEntity, Long> {
  List<ProjectEntity> findByOwnerId(Long ownerId);

  Optional<ProjectEntity> findByIdAndOwnerId(Long id, Long ownerId);
}
