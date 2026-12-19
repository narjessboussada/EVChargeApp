package com.gestion.notificationservice.repository;

import com.gestion.notificationservice.entities.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Integer> {

    // Les plus recentes d'abord
    List<Notification> findByUserIdOrderByDateDesc(int userId);
}