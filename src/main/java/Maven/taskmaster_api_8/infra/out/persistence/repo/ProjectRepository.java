package Maven.taskmaster_api_8.infra.out.persistence.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import Maven.taskmaster_api_8.infra.out.persistence.entity.ProjectEntity;

public interface ProjectRepository extends JpaRepository<ProjectEntity, Long> {

}
