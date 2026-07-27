package com.networkmonitor.repository;

import com.networkmonitor.model.NetworkStat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NetworkStatRepository extends JpaRepository<NetworkStat, Long> {

    List<NetworkStat> findByDeviceIdOrderByRecordedAtDesc(Long deviceId);

    Optional<NetworkStat> findFirstByDeviceIdOrderByRecordedAtDesc(Long deviceId);

    List<NetworkStat> findTop50ByDeviceIdOrderByRecordedAtDesc(Long deviceId);
}
