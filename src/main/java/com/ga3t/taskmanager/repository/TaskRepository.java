package com.ga3t.taskmanager.repository;

import com.ga3t.taskmanager.entity.Priority;
import com.ga3t.taskmanager.entity.Status;
import com.ga3t.taskmanager.entity.TaskEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;


@Repository
public interface TaskRepository extends JpaRepository<TaskEntity, Long> {

    Optional<TaskEntity> findByIdAndUserId(Long taskId, Long userId);
    Page<TaskEntity> findByUserId(Long userId, Pageable pageable);


    Page<TaskEntity> findByUserIdAndStatus(Long userId, Status status, Pageable pageable);


    Page<TaskEntity> findByUserIdAndPriority(Long userId, Priority priority, Pageable pageable);

    Page<TaskEntity> findByUserIdAndStatusAndPriority(
            Long userId, Status status, Priority priority, Pageable pageable);

    boolean existsByIdAndUserId(Long taskId, Long userId);

}
