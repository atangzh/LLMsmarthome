package com.smarthome.repository;

import com.smarthome.model.entity.ParentControl;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ParentControlRepository extends JpaRepository<ParentControl, Long> {

    List<ParentControl> findByParentIdAndChildIdAndIsActive(Long parentId, Long childId, Boolean isActive);

    List<ParentControl> findByChildIdAndIsActive(Long childId, Boolean isActive);

    Optional<ParentControl> findByParentIdAndChildIdAndControlTypeAndIsActive(
            Long parentId, Long childId, ParentControl.ControlType controlType, Boolean isActive);
}