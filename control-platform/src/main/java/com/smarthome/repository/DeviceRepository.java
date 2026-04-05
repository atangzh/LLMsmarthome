package com.smarthome.repository;

import com.smarthome.model.entity.Device;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DeviceRepository extends JpaRepository<Device, String> {
    List<Device> findAll();
    List<Device> findByUserId(Long userId);
    List<Device> findByUserIdIsNull();
    List<Device> findByType(String type);
}