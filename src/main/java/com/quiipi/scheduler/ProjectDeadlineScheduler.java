// package com.quiipi.scheduler;

// import com.quiipi.entity.Project;
// import com.quiipi.entity.enums.ProjectStatus;
// import com.quiipi.repository.ProjectRepository;
// import com.quiipi.service.NotificationService;
// import lombok.RequiredArgsConstructor;
// import lombok.extern.slf4j.Slf4j;
// import org.springframework.scheduling.annotation.Scheduled;
// import org.springframework.stereotype.Component;
// import org.springframework.transaction.annotation.Transactional;

// import java.time.LocalDateTime;
// import java.util.List;

// @Component
// @RequiredArgsConstructor
// @Slf4j
// public class ProjectDeadlineScheduler {
    
//     private final ProjectRepository projectRepository;
//     private final NotificationService notificationService;
    
//     @Scheduled(cron = "${app.scheduler.deadline-check}")
//     @Transactional
//     public void checkProjectDeadlines() {
//         log.info("Running project deadline check");
        
//         LocalDateTime now = LocalDateTime.now();
//         LocalDateTime sevenDaysLater = now.plusDays(7);
        
//         // Check projects with deadlines in next 7 days
//         List<Project> upcomingDeadlines = projectRepository
//                 .findByDeadlineBetweenAndStatusNot(
//                         now,
//                         sevenDaysLater,
//                         ProjectStatus.COMPLETED
//                 );
        
//         for (Project project : upcomingDeadlines) {
//             notificationService.createDeadlineNotification(project);
//             log.info("Created deadline notification for project: {}", project.getName());
//         }
        
//         // Check for overdue projects
//         List<Project> overdueProjects = projectRepository.findOverdueProjects(
//                 now,
//                 List.of(ProjectStatus.COMPLETED, ProjectStatus.CANCELLED)
//         );
        
//         for (Project project : overdueProjects) {
//             if (project.getStatus() != ProjectStatus.ON_HOLD) {
//                 project.setStatus(ProjectStatus.ON_HOLD);
//                 projectRepository.save(project);
//                 log.info("Marked project {} as on hold (overdue)", project.getName());
//             }
//         }
//     }
// }
