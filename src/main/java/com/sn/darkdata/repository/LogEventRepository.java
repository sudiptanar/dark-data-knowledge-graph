package com.sn.darkdata.repository;

import com.sn.darkdata.model.LogEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface LogEventRepository extends JpaRepository<LogEvent, UUID> {
}
