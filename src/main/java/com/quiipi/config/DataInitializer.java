package com.quiipi.config;

import com.quiipi.entity.*;
import com.quiipi.entity.enums.*;
import com.quiipi.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ClientRepository clientRepository;
    private final ProjectRepository projectRepository;
    private final ProjectMilestoneRepository milestoneRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;
    private final NotificationRepository notificationRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;

    private static final String DEMO_USER_EMAIL = "demo@quiipi.com";
    private static final String DEMO_USER_PASSWORD = "Demo123!";
    private static final String DEMO_USER_FIRST_NAME = "Demo";
    private static final String DEMO_USER_LAST_NAME = "User";
    private static final String DEMO_COMPANY = "Quiipi Demo Inc.";

    @Override
    @Transactional
    public void run(String... args) {
        // Check if demo user already exists
        if (userRepository.findByEmail(DEMO_USER_EMAIL).isPresent()) {
            log.info("Demo data already exists. Skipping initialization.");
            return;
        }

        log.info("Starting data initialization...");

        try {
            // Create demo user
            User demoUser = createDemoUser();
            log.info("Created demo user: {}", demoUser.getEmail());

            // Create clients
            List<Client> clients = createClients(demoUser);
            log.info("Created {} clients", clients.size());

            // Create projects for each client
            List<Project> projects = createProjects(clients, demoUser);
            log.info("Created {} projects", projects.size());

            // Create milestones for projects
            List<ProjectMilestone> milestones = createMilestones(projects, demoUser);
            log.info("Created {} milestones", milestones.size());

            // Create subscriptions
            List<Subscription> subscriptions = createSubscriptions(projects, clients, demoUser);
            log.info("Created {} subscriptions", subscriptions.size());

            // Create invoices
            List<Invoice> invoices = createInvoices(projects, clients, demoUser);
            log.info("Created {} invoices", invoices.size());

            // Create payments for some invoices
            createPayments(invoices, demoUser);
            log.info("Created payments for invoices");

            // Create notifications
            createNotifications(demoUser, projects, subscriptions);
            log.info("Created notifications");

            log.info("Data initialization completed successfully!");

        } catch (Exception e) {
            log.error("Error during data initialization", e);
            throw e;
        }
    }

    private User createDemoUser() {
        User user = new User();
        user.setEmail(DEMO_USER_EMAIL);
        user.setPasswordHash(passwordEncoder.encode(DEMO_USER_PASSWORD));
        user.setFirstName(DEMO_USER_FIRST_NAME);
        user.setLastName(DEMO_USER_LAST_NAME);
        user.setCompanyName(DEMO_COMPANY);
        user.setPhone("+1 (555) 123-4567");
        user.setTimezone("America/New_York");
        user.setLocale("en_US");
        user.setRole(UserRole.ADMIN);
        user.setStatus(AccountStatus.ACTIVE);
        user.setLastLoginAt(LocalDateTime.now().minusDays(1));
        user.setCreatedAt(LocalDateTime.now().minusMonths(6));
        user.setUpdatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }

    private List<Client> createClients(User user) {
        LocalDateTime now = LocalDateTime.now();

        // Client 1: TechCorp Solutions (Active)
        Client client1 = new Client();
        client1.setCompanyName("TechCorp Solutions");
        client1.setContactPerson("John Smith");
        client1.setEmail("john.smith@techcorp.com");
        client1.setPhone("+1 (555) 111-2222");
        client1.setAlternatePhone("+1 (555) 111-2223");
        client1.setWebsite("https://techcorp.com");
        client1.setTaxId("12-3456789");
        client1.setBillingAddress(createAddress("123 Business Ave", "San Francisco", "CA", "94105", "USA"));
        client1.setShippingAddress(createAddress("123 Business Ave", "San Francisco", "CA", "94105", "USA"));
        client1.setPaymentTerms("Net 30");
        client1.setCreditLimit(new BigDecimal("50000"));
        client1.setCurrency("USD");
        client1.setStatus(ClientStatus.ACTIVE);
        client1.setNotes("Premium client since 2023. Handles high-volume e-commerce.");
        client1.setUserId(user.getId());
        client1.setCreatedAt(now.minusMonths(5));
        client1.setUpdatedAt(now.minusDays(10));

        // Client 2: Digital Dynamics (Active)
        Client client2 = new Client();
        client2.setCompanyName("Digital Dynamics");
        client2.setContactPerson("Sarah Johnson");
        client2.setEmail("sarah.johnson@digitaldynamics.io");
        client2.setPhone("+1 (555) 222-3333");
        client2.setAlternatePhone("+1 (555) 222-3334");
        client2.setWebsite("https://digitaldynamics.io");
        client2.setTaxId("23-4567890");
        client2.setBillingAddress(createAddress("456 Tech Street", "Austin", "TX", "78701", "USA"));
        client2.setShippingAddress(createAddress("456 Tech Street", "Austin", "TX", "78701", "USA"));
        client2.setPaymentTerms("Net 15");
        client2.setCreditLimit(new BigDecimal("25000"));
        client2.setCurrency("USD");
        client2.setStatus(ClientStatus.ACTIVE);
        client2.setNotes("Fast-growing startup. Quick payments.");
        client2.setUserId(user.getId());
        client2.setCreatedAt(now.minusMonths(4));
        client2.setUpdatedAt(now.minusDays(5));

        // Client 3: Creative Minds Agency (Active)
        Client client3 = new Client();
        client3.setCompanyName("Creative Minds Agency");
        client3.setContactPerson("Mike Wilson");
        client3.setEmail("mike.wilson@creativeminds.com");
        client3.setPhone("+1 (555) 333-4444");
        client3.setAlternatePhone("+1 (555) 333-4445");
        client3.setWebsite("https://creativeminds.com");
        client3.setTaxId("34-5678901");
        client3.setBillingAddress(createAddress("789 Design Blvd", "New York", "NY", "10001", "USA"));
        client3.setShippingAddress(createAddress("789 Design Blvd", "New York", "NY", "10001", "USA"));
        client3.setPaymentTerms("Net 30");
        client3.setCreditLimit(new BigDecimal("35000"));
        client3.setCurrency("USD");
        client3.setStatus(ClientStatus.ACTIVE);
        client3.setNotes("Design agency with multiple ongoing projects.");
        client3.setUserId(user.getId());
        client3.setCreatedAt(now.minusMonths(3));
        client3.setUpdatedAt(now.minusDays(2));

        // Client 4: Startup Labs (Active - Lead)
        Client client4 = new Client();
        client4.setCompanyName("Startup Labs");
        client4.setContactPerson("Emily Chen");
        client4.setEmail("emily.chen@startuplabs.io");
        client4.setPhone("+1 (555) 444-5555");
        client4.setWebsite("https://startuplabs.io");
        client4.setTaxId("45-6789012");
        client4.setBillingAddress(createAddress("321 Innovation Way", "Seattle", "WA", "98101", "USA"));
        client4.setShippingAddress(createAddress("321 Innovation Way", "Seattle", "WA", "98101", "USA"));
        client4.setPaymentTerms("Net 7");
        client4.setCreditLimit(new BigDecimal("10000"));
        client4.setCurrency("USD");
        client4.setStatus(ClientStatus.LEAD);
        client4.setNotes("Early stage startup. Potential for growth.");
        client4.setUserId(user.getId());
        client4.setCreatedAt(now.minusMonths(2));
        client4.setUpdatedAt(now.minusDays(1));

        // Client 5: Inactive Client Corp (Inactive)
        Client client5 = new Client();
        client5.setCompanyName("Inactive Client Corp");
        client5.setContactPerson("Robert Brown");
        client5.setEmail("robert.brown@inactive.com");
        client5.setPhone("+1 (555) 555-6666");
        client5.setBillingAddress(createAddress("654 Old Road", "Chicago", "IL", "60601", "USA"));
        client5.setShippingAddress(createAddress("654 Old Road", "Chicago", "IL", "60601", "USA"));
        client5.setPaymentTerms("Net 30");
        client5.setCreditLimit(new BigDecimal("5000"));
        client5.setCurrency("USD");
        client5.setStatus(ClientStatus.INACTIVE);
        client5.setNotes("Former client - no active projects");
        client5.setUserId(user.getId());
        client5.setCreatedAt(now.minusMonths(6));
        client5.setUpdatedAt(now.minusMonths(2));

        return clientRepository.saveAll(Arrays.asList(client1, client2, client3, client4, client5));
    }

    private Address createAddress(String street, String city, String state, String postalCode, String country) {
        Address address = new Address();
        address.setStreet(street);
        address.setCity(city);
        address.setState(state);
        address.setPostalCode(postalCode);
        address.setCountry(country);
        return address;
    }

    private List<Project> createProjects(List<Client> clients, User user) {
        LocalDateTime now = LocalDateTime.now();

        // Project 1: E-commerce Platform Redesign (IN_PROGRESS, HIGH priority)
        Project project1 = new Project();
        project1.setName("E-commerce Platform Redesign");
        project1.setDescription("Complete overhaul of e-commerce platform with modern tech stack. Includes new frontend, backend API optimization, and database migration.");
        project1.setClient(clients.get(0));
        project1.setStartDate(now.minusMonths(2));
        project1.setDeadline(now.plusMonths(1));
        project1.setStatus(ProjectStatus.IN_PROGRESS);
        project1.setPriority(ProjectPriority.HIGH);
        project1.setEstimatedBudget(new BigDecimal("75000"));
        project1.setActualCost(new BigDecimal("45000"));
        project1.setHourlyRate(new BigDecimal("150"));
        project1.setRepositoryUrl("https://github.com/techcorp/ecommerce-redesign");
        project1.setStagingUrl("https://staging.ecom.techcorp.com");
        project1.setProductionUrl("https://www.techcorp.com");
        project1.setUserId(user.getId());
        project1.setCreatedAt(now.minusMonths(2));
        project1.setUpdatedAt(now.minusDays(5));

        // Project 2: Mobile App Development (IN_PROGRESS, CRITICAL priority)
        Project project2 = new Project();
        project2.setName("Mobile App Development");
        project2.setDescription("iOS and Android app for client's main service using React Native. Features include push notifications, offline mode, and real-time sync.");
        project2.setClient(clients.get(0));
        project2.setStartDate(now.minusMonths(1));
        project2.setDeadline(now.plusMonths(2));
        project2.setStatus(ProjectStatus.IN_PROGRESS);
        project2.setPriority(ProjectPriority.CRITICAL);
        project2.setEstimatedBudget(new BigDecimal("120000"));
        project2.setActualCost(new BigDecimal("30000"));
        project2.setHourlyRate(new BigDecimal("175"));
        project2.setRepositoryUrl("https://github.com/techcorp/mobile-app");
        project2.setStagingUrl("https://staging-app.techcorp.com");
        project2.setUserId(user.getId());
        project2.setCreatedAt(now.minusMonths(1));
        project2.setUpdatedAt(now.minusDays(3));

        // Project 3: Website Migration (IN_PROGRESS, MEDIUM priority)
        Project project3 = new Project();
        project3.setName("Website Migration");
        project3.setDescription("Migrate existing WordPress website to new AWS hosting platform. Includes database transfer, SSL setup, and DNS configuration.");
        project3.setClient(clients.get(1));
        project3.setStartDate(now.minusWeeks(2));
        project3.setDeadline(now.plusWeeks(2));
        project3.setStatus(ProjectStatus.IN_PROGRESS);
        project3.setPriority(ProjectPriority.MEDIUM);
        project3.setEstimatedBudget(new BigDecimal("15000"));
        project3.setActualCost(new BigDecimal("5000"));
        project3.setHourlyRate(new BigDecimal("125"));
        project3.setUserId(user.getId());
        project3.setCreatedAt(now.minusWeeks(2));
        project3.setUpdatedAt(now.minusDays(1));

        // Project 4: SEO Optimization (PLANNING, LOW priority)
        Project project4 = new Project();
        project4.setName("SEO Optimization");
        project4.setDescription("Complete SEO audit and optimization for client's website. Includes keyword research, content optimization, and backlink strategy.");
        project4.setClient(clients.get(1));
        project4.setStartDate(now.minusWeeks(1));
        project4.setDeadline(now.plusWeeks(3));
        project4.setStatus(ProjectStatus.PLANNING);
        project4.setPriority(ProjectPriority.LOW);
        project4.setEstimatedBudget(new BigDecimal("8000"));
        project4.setHourlyRate(new BigDecimal("135"));
        project4.setUserId(user.getId());
        project4.setCreatedAt(now.minusWeeks(1));
        project4.setUpdatedAt(now);

        // Project 5: Brand Redesign (ON_HOLD, MEDIUM priority - Overdue)
        Project project5 = new Project();
        project5.setName("Brand Redesign");
        project5.setDescription("Complete brand identity redesign including logo, color palette, typography, and brand guidelines.");
        project5.setClient(clients.get(2));
        project5.setStartDate(now.minusMonths(3));
        project5.setDeadline(now.minusWeeks(1)); // Overdue
        project5.setStatus(ProjectStatus.ON_HOLD);
        project5.setPriority(ProjectPriority.MEDIUM);
        project5.setEstimatedBudget(new BigDecimal("25000"));
        project5.setActualCost(new BigDecimal("18000"));
        project5.setHourlyRate(new BigDecimal("135"));
        project5.setUserId(user.getId());
        project5.setCreatedAt(now.minusMonths(3));
        project5.setUpdatedAt(now.minusWeeks(1));

        // Project 6: Marketing Campaign (IN_PROGRESS, HIGH priority)
        Project project6 = new Project();
        project6.setName("Q2 Marketing Campaign");
        project6.setDescription("Digital marketing campaign for Q2 including social media, email marketing, and PPC ads.");
        project6.setClient(clients.get(2));
        project6.setStartDate(now.minusWeeks(4));
        project6.setDeadline(now.plusWeeks(4));
        project6.setStatus(ProjectStatus.IN_PROGRESS);
        project6.setPriority(ProjectPriority.HIGH);
        project6.setEstimatedBudget(new BigDecimal("35000"));
        project6.setActualCost(new BigDecimal("15000"));
        project6.setHourlyRate(new BigDecimal("140"));
        project6.setUserId(user.getId());
        project6.setCreatedAt(now.minusWeeks(4));
        project6.setUpdatedAt(now.minusDays(2));

        // Project 7: MVP Development (IN_PROGRESS, HIGH priority)
        Project project7 = new Project();
        project7.setName("MVP Development");
        project7.setDescription("Minimum Viable Product for startup. Core features only with fast time-to-market.");
        project7.setClient(clients.get(3));
        project7.setStartDate(now.minusWeeks(3));
        project7.setDeadline(now.plusMonths(1));
        project7.setStatus(ProjectStatus.IN_PROGRESS);
        project7.setPriority(ProjectPriority.HIGH);
        project7.setEstimatedBudget(new BigDecimal("45000"));
        project7.setActualCost(new BigDecimal("20000"));
        project7.setHourlyRate(new BigDecimal("125"));
        project7.setRepositoryUrl("https://github.com/startuplabs/mvp");
        project7.setStagingUrl("https://staging.startuplabs.io");
        project7.setUserId(user.getId());
        project7.setCreatedAt(now.minusWeeks(3));
        project7.setUpdatedAt(now.minusDays(1));

        // Project 8: Legacy System Upgrade (COMPLETED, HIGH priority)
        Project project8 = new Project();
        project8.setName("Legacy System Upgrade");
        project8.setDescription("Upgrade legacy PHP system to modern Java Spring Boot application.");
        project8.setClient(clients.get(0));
        project8.setStartDate(now.minusMonths(4));
        project8.setDeadline(now.minusWeeks(2));
        project8.setCompletedDate(now.minusWeeks(2));
        project8.setStatus(ProjectStatus.COMPLETED);
        project8.setPriority(ProjectPriority.HIGH);
        project8.setEstimatedBudget(new BigDecimal("95000"));
        project8.setActualCost(new BigDecimal("87000"));
        project8.setHourlyRate(new BigDecimal("160"));
        project8.setRepositoryUrl("https://github.com/techcorp/legacy-upgrade");
        project8.setUserId(user.getId());
        project8.setCreatedAt(now.minusMonths(4));
        project8.setUpdatedAt(now.minusWeeks(2));

        // Project 9: Security Audit (PLANNING, CRITICAL priority)
        Project project9 = new Project();
        project9.setName("Security Audit");
        project9.setDescription("Complete security audit and penetration testing for all client systems.");
        project9.setClient(clients.get(1));
        project9.setStartDate(now.minusWeeks(1));
        project9.setDeadline(now.plusWeeks(1));
        project9.setStatus(ProjectStatus.PLANNING);
        project9.setPriority(ProjectPriority.CRITICAL);
        project9.setEstimatedBudget(new BigDecimal("20000"));
        project9.setHourlyRate(new BigDecimal("200"));
        project9.setUserId(user.getId());
        project9.setCreatedAt(now.minusWeeks(1));
        project9.setUpdatedAt(now);

        // Project 10: Cancelled Project (CANCELLED, MEDIUM priority)
        Project project10 = new Project();
        project10.setName("Cancelled Project");
        project10.setDescription("Project that was cancelled due to budget constraints");
        project10.setClient(clients.get(2));
        project10.setStartDate(now.minusMonths(2));
        project10.setDeadline(now.plusMonths(1));
        project10.setStatus(ProjectStatus.CANCELLED);
        project10.setPriority(ProjectPriority.MEDIUM);
        project10.setEstimatedBudget(new BigDecimal("30000"));
        project10.setActualCost(new BigDecimal("5000"));
        project10.setHourlyRate(new BigDecimal("130"));
        project10.setUserId(user.getId());
        project10.setCreatedAt(now.minusMonths(2));
        project10.setUpdatedAt(now.minusMonths(1));

        return projectRepository.saveAll(Arrays.asList(
                project1, project2, project3, project4, project5,
                project6, project7, project8, project9, project10
        ));
    }

    private List<ProjectMilestone> createMilestones(List<Project> projects, User user) {
        LocalDateTime now = LocalDateTime.now();

        // Milestones for Project 1 (E-commerce Platform)
        ProjectMilestone m1p1 = createMilestone(projects.get(0), "Requirements Analysis", 
                "Gather and document all requirements from stakeholders", 
                now.minusWeeks(7), MilestoneStatus.COMPLETED, 
                new BigDecimal("5000"), false, user);

        ProjectMilestone m2p1 = createMilestone(projects.get(0), "UI/UX Design", 
                "Create wireframes, prototypes, and final designs", 
                now.minusWeeks(5), MilestoneStatus.COMPLETED, 
                new BigDecimal("7500"), true, user);

        ProjectMilestone m3p1 = createMilestone(projects.get(0), "Frontend Development", 
                "Implement responsive frontend using React", 
                now.minusWeeks(3), MilestoneStatus.COMPLETED, 
                new BigDecimal("15000"), true, user);

        ProjectMilestone m4p1 = createMilestone(projects.get(0), "Backend Development", 
                "Develop API and database", 
                now.minusWeeks(1), MilestoneStatus.IN_PROGRESS, 
                new BigDecimal("20000"), false, user);

        ProjectMilestone m5p1 = createMilestone(projects.get(0), "Testing & QA", 
                "Comprehensive testing and bug fixing", 
                now.plusWeeks(2), MilestoneStatus.PENDING, 
                new BigDecimal("10000"), false, user);

        ProjectMilestone m6p1 = createMilestone(projects.get(0), "Deployment", 
                "Deploy to production and monitor", 
                now.plusWeeks(4), MilestoneStatus.PENDING, 
                new BigDecimal("5000"), false, user);

        // Milestones for Project 2 (Mobile App)
        ProjectMilestone m1p2 = createMilestone(projects.get(1), "App Architecture", 
                "Design app architecture and data flow", 
                now.minusWeeks(3), MilestoneStatus.COMPLETED, 
                new BigDecimal("8000"), true, user);

        ProjectMilestone m2p2 = createMilestone(projects.get(1), "UI Implementation", 
                "Implement UI screens and navigation", 
                now.minusWeeks(1), MilestoneStatus.IN_PROGRESS, 
                new BigDecimal("12000"), false, user);

        ProjectMilestone m3p2 = createMilestone(projects.get(1), "API Integration", 
                "Integrate with backend APIs", 
                now.plusWeeks(2), MilestoneStatus.PENDING, 
                new BigDecimal("15000"), false, user);

        // Milestones for Project 5 (Brand Redesign - Overdue)
        ProjectMilestone m1p5 = createMilestone(projects.get(4), "Brand Strategy", 
                "Define brand strategy and positioning", 
                now.minusWeeks(10), MilestoneStatus.COMPLETED, 
                new BigDecimal("4000"), true, user);

        ProjectMilestone m2p5 = createMilestone(projects.get(4), "Logo Design", 
                "Create logo variations", 
                now.minusWeeks(6), MilestoneStatus.COMPLETED, 
                new BigDecimal("5000"), true, user);

        ProjectMilestone m3p5 = createMilestone(projects.get(4), "Color Palette", 
                "Define color palette", 
                now.minusWeeks(4), MilestoneStatus.COMPLETED, 
                new BigDecimal("2000"), true, user);

        ProjectMilestone m4p5 = createMilestone(projects.get(4), "Typography", 
                "Select typography", 
                now.minusWeeks(2), MilestoneStatus.PENDING, 
                new BigDecimal("1500"), false, user);

        // Milestones for Project 7 (MVP Development)
        ProjectMilestone m1p7 = createMilestone(projects.get(6), "Sprint 1: Core Features", 
                "Implement core features", 
                now.plusWeeks(1), MilestoneStatus.PENDING, 
                new BigDecimal("15000"), false, user);

        ProjectMilestone m2p7 = createMilestone(projects.get(6), "Sprint 2: User Auth", 
                "Implement user authentication", 
                now.plusWeeks(2), MilestoneStatus.PENDING, 
                new BigDecimal("10000"), false, user);

        ProjectMilestone m3p7 = createMilestone(projects.get(6), "Sprint 3: Testing", 
                "Testing and bug fixes", 
                now.plusWeeks(3), MilestoneStatus.PENDING, 
                new BigDecimal("8000"), false, user);

        // Milestones for Project 8 (Completed Project)
        ProjectMilestone m1p8 = createMilestone(projects.get(7), "System Analysis", 
                "Analyze legacy system", 
                now.minusMonths(3).minusWeeks(2), MilestoneStatus.COMPLETED, 
                new BigDecimal("15000"), true, user);

        ProjectMilestone m2p8 = createMilestone(projects.get(7), "Database Migration", 
                "Migrate database", 
                now.minusMonths(2).minusWeeks(1), MilestoneStatus.COMPLETED, 
                new BigDecimal("25000"), true, user);

        ProjectMilestone m3p8 = createMilestone(projects.get(7), "Application Rewrite", 
                "Rewrite application", 
                now.minusMonths(1), MilestoneStatus.COMPLETED, 
                new BigDecimal("35000"), true, user);

        ProjectMilestone m4p8 = createMilestone(projects.get(7), "Deployment", 
                "Deploy new system", 
                now.minusWeeks(2), MilestoneStatus.COMPLETED, 
                new BigDecimal("12000"), true, user);

        return milestoneRepository.saveAll(Arrays.asList(
                m1p1, m2p1, m3p1, m4p1, m5p1, m6p1,
                m1p2, m2p2, m3p2,
                m1p5, m2p5, m3p5, m4p5,
                m1p7, m2p7, m3p7,
                m1p8, m2p8, m3p8, m4p8
        ));
    }

    private ProjectMilestone createMilestone(Project project, String name, String description, 
                                            LocalDateTime dueDate, MilestoneStatus status, 
                                            BigDecimal amount, boolean invoiceGenerated, User user) {
        ProjectMilestone milestone = new ProjectMilestone();
        milestone.setProject(project);
        milestone.setName(name);
        milestone.setDescription(description);
        milestone.setDueDate(dueDate);
        milestone.setStatus(status);
        milestone.setPaymentAmount(amount);
        milestone.setInvoiceGenerated(invoiceGenerated);
        milestone.setUserId(user.getId());
        if (status == MilestoneStatus.COMPLETED) {
            milestone.setCompletedDate(dueDate.plusDays(1));
        }
        if (invoiceGenerated) {
            milestone.setInvoiceId(UUID.randomUUID().toString());
        }
        return milestone;
    }

    private List<Subscription> createSubscriptions(List<Project> projects, List<Client> clients, User user) {
        LocalDateTime now = LocalDateTime.now();

        // Subscription 1: Domain renewal (expiring in 30 days)
        Subscription sub1 = new Subscription();
        sub1.setName("techcorp.com Domain");
        sub1.setType(SubscriptionType.DOMAIN);
        sub1.setProvider("Namecheap");
        sub1.setProviderAccountId("NC-123456");
        sub1.setProject(projects.get(0));
        sub1.setClient(clients.get(0));
        sub1.setDomainName("techcorp.com");
        sub1.setCost(new BigDecimal("12.99"));
        sub1.setCurrency("USD");
        sub1.setBillingCycle(BillingCycle.YEARLY);
        sub1.setPurchaseDate(now.minusMonths(11));
        sub1.setStartDate(now.minusMonths(11));
        sub1.setExpiryDate(now.plusMonths(1)); // Expiring in 30 days
        sub1.setStatus(SubscriptionStatus.ACTIVE);
        sub1.setAutoRenew(true);
        sub1.setRenewalUrl("https://namecheap.com/renew/techcorp.com");
        sub1.setLoginCredentials("user: admin@techcorp.com");
        sub1.setNotes("Auto-renew enabled");
        sub1.setNotifyDaysBefore(30);
        sub1.setNotificationSent30d(false);
        sub1.setNotificationSent15d(false);
        sub1.setNotificationSent7d(false);
        sub1.setNotificationSent1d(false);
        sub1.setUserId(user.getId());

        // Subscription 2: Hosting (expiring in 21 days)
        Subscription sub2 = new Subscription();
        sub2.setName("DigitalOcean Droplet");
        sub2.setType(SubscriptionType.HOSTING);
        sub2.setProvider("DigitalOcean");
        sub2.setProviderAccountId("DO-789012");
        sub2.setProject(projects.get(0));
        sub2.setClient(clients.get(0));
        sub2.setHostingPlan("Basic Droplet - 2GB RAM");
        sub2.setCost(new BigDecimal("20.00"));
        sub2.setCurrency("USD");
        sub2.setBillingCycle(BillingCycle.MONTHLY);
        sub2.setPurchaseDate(now.minusMonths(2));
        sub2.setStartDate(now.minusMonths(2));
        sub2.setExpiryDate(now.plusWeeks(3)); // Expiring in 21 days
        sub2.setStatus(SubscriptionStatus.ACTIVE);
        sub2.setAutoRenew(true);
        sub2.setRenewalUrl("https://cloud.digitalocean.com/billing");
        sub2.setNotes("Basic droplet for staging environment");
        sub2.setNotifyDaysBefore(7);
        sub2.setNotificationSent30d(false);
        sub2.setNotificationSent15d(false);
        sub2.setNotificationSent7d(false);
        sub2.setNotificationSent1d(false);
        sub2.setUserId(user.getId());

        // Subscription 3: Domain (active - long expiry)
        Subscription sub3 = new Subscription();
        sub3.setName("digitaldynamics.io Domain");
        sub3.setType(SubscriptionType.DOMAIN);
        sub3.setProvider("GoDaddy");
        sub3.setProviderAccountId("GD-345678");
        sub3.setProject(projects.get(2));
        sub3.setClient(clients.get(1));
        sub3.setDomainName("digitaldynamics.io");
        sub3.setCost(new BigDecimal("14.99"));
        sub3.setCurrency("USD");
        sub3.setBillingCycle(BillingCycle.YEARLY);
        sub3.setPurchaseDate(now.minusMonths(2));
        sub3.setStartDate(now.minusMonths(2));
        sub3.setExpiryDate(now.plusMonths(10));
        sub3.setStatus(SubscriptionStatus.ACTIVE);
        sub3.setAutoRenew(true);
        sub3.setRenewalUrl("https://godaddy.com/renew");
        sub3.setNotifyDaysBefore(30);
        sub3.setNotificationSent30d(false);
        sub3.setNotificationSent15d(false);
        sub3.setNotificationSent7d(false);
        sub3.setNotificationSent1d(false);
        sub3.setUserId(user.getId());

        // Subscription 4: SSL Certificate (free/active)
        Subscription sub4 = new Subscription();
        sub4.setName("Let's Encrypt SSL");
        sub4.setType(SubscriptionType.SSL);
        sub4.setProvider("Let's Encrypt");
        sub4.setProject(projects.get(4));
        sub4.setClient(clients.get(2));
        sub4.setCost(new BigDecimal("0"));
        sub4.setCurrency("USD");
        sub4.setBillingCycle(BillingCycle.YEARLY);
        sub4.setPurchaseDate(now.minusMonths(3));
        sub4.setStartDate(now.minusMonths(3));
        sub4.setExpiryDate(now.plusMonths(9));
        sub4.setStatus(SubscriptionStatus.ACTIVE);
        sub4.setAutoRenew(true);
        sub4.setNotes("Free SSL certificate - auto-renewing");
        sub4.setNotifyDaysBefore(30);
        sub4.setNotificationSent30d(false);
        sub4.setNotificationSent15d(false);
        sub4.setNotificationSent7d(false);
        sub4.setNotificationSent1d(false);
        sub4.setUserId(user.getId());

        // Subscription 5: Expired Domain
        Subscription sub5 = new Subscription();
        sub5.setName("Expired Domain");
        sub5.setType(SubscriptionType.DOMAIN);
        sub5.setProvider("Namecheap");
        sub5.setClient(clients.get(0));
        sub5.setDomainName("old-domain.com");
        sub5.setCost(new BigDecimal("12.99"));
        sub5.setCurrency("USD");
        sub5.setBillingCycle(BillingCycle.YEARLY);
        sub5.setPurchaseDate(now.minusMonths(13));
        sub5.setStartDate(now.minusMonths(13));
        sub5.setExpiryDate(now.minusMonths(1)); // Expired
        sub5.setStatus(SubscriptionStatus.EXPIRED);
        sub5.setAutoRenew(false);
        sub5.setNotes("Needs renewal - client notified");
        sub5.setNotifyDaysBefore(30);
        sub5.setNotificationSent30d(true);
        sub5.setNotificationSent15d(true);
        sub5.setNotificationSent7d(true);
        sub5.setNotificationSent1d(true);
        sub5.setUserId(user.getId());

        // Subscription 6: Microsoft 365 (expiring in 14 days)
        Subscription sub6 = new Subscription();
        sub6.setName("Microsoft 365 Business");
        sub6.setType(SubscriptionType.TOOL);
        sub6.setProvider("Microsoft");
        sub6.setProviderAccountId("MS-901234");
        sub6.setProject(projects.get(1));
        sub6.setClient(clients.get(0));
        sub6.setCost(new BigDecimal("12.50"));
        sub6.setCurrency("USD");
        sub6.setBillingCycle(BillingCycle.MONTHLY);
        sub6.setPurchaseDate(now.minusMonths(3));
        sub6.setStartDate(now.minusMonths(3));
        sub6.setExpiryDate(now.plusWeeks(2)); // Expiring in 14 days
        sub6.setStatus(SubscriptionStatus.ACTIVE);
        sub6.setAutoRenew(true);
        sub6.setRenewalUrl("https://admin.microsoft.com");
        sub6.setLoginCredentials("admin@techcorp.com");
        sub6.setNotes("5 user licenses");
        sub6.setNotifyDaysBefore(15);
        sub6.setNotificationSent30d(false);
        sub6.setNotificationSent15d(false);
        sub6.setNotificationSent7d(false);
        sub6.setNotificationSent1d(false);
        sub6.setUserId(user.getId());

        // Subscription 7: AWS Hosting (expiring in 7 days - CRITICAL)
        Subscription sub7 = new Subscription();
        sub7.setName("AWS EC2 Instance");
        sub7.setType(SubscriptionType.HOSTING);
        sub7.setProvider("AWS");
        sub7.setProviderAccountId("AWS-567890");
        sub7.setProject(projects.get(6));
        sub7.setClient(clients.get(3));
        sub7.setHostingPlan("t3.medium");
        sub7.setCost(new BigDecimal("45.00"));
        sub7.setCurrency("USD");
        sub7.setBillingCycle(BillingCycle.MONTHLY);
        sub7.setPurchaseDate(now.minusMonths(1));
        sub7.setStartDate(now.minusMonths(1));
        sub7.setExpiryDate(now.plusWeeks(1)); // Expiring in 7 days
        sub7.setStatus(SubscriptionStatus.ACTIVE);
        sub7.setAutoRenew(true);
        sub7.setRenewalUrl("https://console.aws.amazon.com");
        sub7.setNotes("EC2 instance for MVP hosting");
        sub7.setNotifyDaysBefore(7);
        sub7.setNotificationSent30d(false);
        sub7.setNotificationSent15d(false);
        sub7.setNotificationSent7d(false);
        sub7.setNotificationSent1d(false);
        sub7.setUserId(user.getId());

        // Subscription 8: GitHub Enterprise (active)
        Subscription sub8 = new Subscription();
        sub8.setName("GitHub Enterprise");
        sub8.setType(SubscriptionType.TOOL);
        sub8.setProvider("GitHub");
        sub8.setProviderAccountId("GH-123789");
        sub8.setClient(clients.get(0));
        sub8.setCost(new BigDecimal("21.00"));
        sub8.setCurrency("USD");
        sub8.setBillingCycle(BillingCycle.MONTHLY);
        sub8.setPurchaseDate(now.minusMonths(2));
        sub8.setStartDate(now.minusMonths(2));
        sub8.setExpiryDate(now.plusMonths(1));
        sub8.setStatus(SubscriptionStatus.ACTIVE);
        sub8.setAutoRenew(true);
        sub8.setRenewalUrl("https://github.com/enterprise");
        sub8.setNotes("10 user licenses");
        sub8.setNotifyDaysBefore(30);
        sub8.setNotificationSent30d(false);
        sub8.setNotificationSent15d(false);
        sub8.setNotificationSent7d(false);
        sub8.setNotificationSent1d(false);
        sub8.setUserId(user.getId());

        return subscriptionRepository.saveAll(Arrays.asList(sub1, sub2, sub3, sub4, sub5, sub6, sub7, sub8));
    }

    private List<Invoice> createInvoices(List<Project> projects, List<Client> clients, User user) {
        LocalDateTime now = LocalDateTime.now();

        // Invoice 1: PAID - Initial deposit
        Invoice inv1 = createBaseInvoice("INV-2024-001", clients.get(0), projects.get(0),
                now.minusMonths(2), now.minusMonths(1).minusDays(15), now.minusMonths(1).minusDays(10),
                InvoiceStatus.PAID, new BigDecimal("15000"), new BigDecimal("15000"), new BigDecimal("0"),
                "Initial deposit for e-commerce project", user);
        addInvoiceItem(inv1, "Initial Deposit", "DEPOSIT", 1, new BigDecimal("15000"), BigDecimal.ZERO, "50% deposit");

        // Invoice 2: PARTIALLY_PAID - Milestone payments
        Invoice inv2 = createBaseInvoice("INV-2024-002", clients.get(0), projects.get(0),
                now.minusWeeks(3), now.plusWeeks(1), null,
                InvoiceStatus.PARTIALLY_PAID, new BigDecimal("12500"), new BigDecimal("5000"), new BigDecimal("7500"),
                "Milestone payments for e-commerce", user);
        addInvoiceItem(inv2, "UI/UX Design", "MILESTONE", 1, new BigDecimal("7500"), BigDecimal.ZERO, "Design phase");
        addInvoiceItem(inv2, "Frontend Development - Partial", "MILESTONE", 1, new BigDecimal("5000"), BigDecimal.ZERO, "50% of frontend");

        // Invoice 3: SENT - Website migration
        Invoice inv3 = createBaseInvoice("INV-2024-003", clients.get(1), projects.get(2),
                now.minusWeeks(1), now.plusWeeks(2), null,
                InvoiceStatus.SENT, new BigDecimal("5000"), new BigDecimal("0"), new BigDecimal("5000"),
                "Website migration services", user);
        addInvoiceItem(inv3, "Migration Setup", "SERVICE", 1, new BigDecimal("2000"), BigDecimal.ZERO, "Initial setup");
        addInvoiceItem(inv3, "Data Transfer", "SERVICE", 1, new BigDecimal("3000"), BigDecimal.ZERO, "Transfer 50GB data");

        // Invoice 4: OVERDUE - Brand redesign
        Invoice inv4 = createBaseInvoice("INV-2024-004", clients.get(2), projects.get(4),
                now.minusMonths(1), now.minusWeeks(1), null,
                InvoiceStatus.OVERDUE, new BigDecimal("18000"), new BigDecimal("0"), new BigDecimal("18000"),
                "Brand redesign - final payment", user);
        addInvoiceItem(inv4, "Brand Strategy", "MILESTONE", 1, new BigDecimal("4000"), BigDecimal.ZERO, "Completed");
        addInvoiceItem(inv4, "Logo Design", "MILESTONE", 1, new BigDecimal("5000"), BigDecimal.ZERO, "Completed");
        addInvoiceItem(inv4, "Brand Guidelines", "MILESTONE", 1, new BigDecimal("9000"), BigDecimal.ZERO, "Final delivery");

        // Invoice 5: DRAFT - MVP development
        Invoice inv5 = createBaseInvoice("INV-2024-005", clients.get(3), projects.get(6),
                now, now.plusWeeks(2), null,
                InvoiceStatus.DRAFT, new BigDecimal("20000"), new BigDecimal("0"), new BigDecimal("20000"),
                "MVP development - milestone 1", user);
        addInvoiceItem(inv5, "App Architecture", "MILESTONE", 1, new BigDecimal("8000"), new BigDecimal("10"), "10% discount");
        addInvoiceItem(inv5, "UI Implementation", "MILESTONE", 1, new BigDecimal("12000"), BigDecimal.ZERO, "");

        // Invoice 6: PAID - SEO services with tax
        Invoice inv6 = createBaseInvoice("INV-2024-006", clients.get(1), projects.get(3),
                now.minusWeeks(2), now.minusDays(2), now.minusDays(1),
                InvoiceStatus.PAID, new BigDecimal("8640"), new BigDecimal("8640"), new BigDecimal("0"),
                "SEO services with tax", user);
        addInvoiceItem(inv6, "SEO Audit", "SERVICE", 1, new BigDecimal("3000"), BigDecimal.ZERO, "");
        addInvoiceItem(inv6, "Keyword Research", "SERVICE", 1, new BigDecimal("2000"), BigDecimal.ZERO, "");
        addInvoiceItem(inv6, "Content Optimization", "SERVICE", 10, new BigDecimal("300"), BigDecimal.ZERO, "10 pages @ $300");
        
        // Set tax for invoice 6
        inv6.setTaxRate(new BigDecimal("8"));
        inv6.setTaxAmount(new BigDecimal("640"));
        inv6.setSubtotal(new BigDecimal("8000"));
        inv6.setTotalAmount(new BigDecimal("8640"));

        // Invoice 7: CANCELLED - Cancelled project
        Invoice inv7 = createBaseInvoice("INV-2024-007", clients.get(2), projects.get(9),
                now.minusMonths(1), now.minusWeeks(2), null,
                InvoiceStatus.CANCELLED, new BigDecimal("5000"), new BigDecimal("0"), new BigDecimal("0"),
                "Cancelled project invoice", user);
        addInvoiceItem(inv7, "Initial Consultation", "SERVICE", 1, new BigDecimal("5000"), BigDecimal.ZERO, "Cancelled");

        // Invoice 8: OVERDUE - Hosting services
        Invoice inv8 = createBaseInvoice("INV-2024-008", clients.get(0), projects.get(1),
                now.minusMonths(1).minusDays(15), now.minusDays(5), null,
                InvoiceStatus.OVERDUE, new BigDecimal("3500"), new BigDecimal("0"), new BigDecimal("3500"),
                "Monthly hosting services", user);
        addInvoiceItem(inv8, "Hosting - January", "SERVICE", 1, new BigDecimal("2000"), BigDecimal.ZERO, "DigitalOcean");
        addInvoiceItem(inv8, "Domain Renewal", "SERVICE", 1, new BigDecimal("1500"), BigDecimal.ZERO, "Namecheap");

        // Invoice 9: SENT - Consulting services
        Invoice inv9 = createBaseInvoice("INV-2024-009", clients.get(2), projects.get(5),
                now.minusDays(5), now.plusWeeks(2), null,
                InvoiceStatus.SENT, new BigDecimal("4200"), new BigDecimal("0"), new BigDecimal("4200"),
                "Marketing consulting - 20 hours", user);
        addInvoiceItem(inv9, "Consulting Services", "SERVICE", 20, new BigDecimal("210"), BigDecimal.ZERO, "20 hours @ $210/hr");

        return invoiceRepository.saveAll(Arrays.asList(inv1, inv2, inv3, inv4, inv5, inv6, inv7, inv8, inv9));
    }

    private Invoice createBaseInvoice(String invoiceNumber, Client client, Project project,
                                     LocalDateTime issueDate, LocalDateTime dueDate,
                                     LocalDateTime paidDate, InvoiceStatus status,
                                     BigDecimal totalAmount, BigDecimal amountPaid,
                                     BigDecimal pendingBalance, String notes, User user) {
        Invoice invoice = new Invoice();
        invoice.setInvoiceNumber(invoiceNumber);
        invoice.setClient(client);
        invoice.setProject(project);
        invoice.setIssueDate(issueDate);
        invoice.setDueDate(dueDate);
        invoice.setPaidDate(paidDate);
        invoice.setStatus(status);
        invoice.setSubtotal(totalAmount);
        invoice.setTaxRate(BigDecimal.ZERO);
        invoice.setTaxAmount(BigDecimal.ZERO);
        invoice.setDiscountAmount(BigDecimal.ZERO);
        invoice.setTotalAmount(totalAmount);
        invoice.setAmountPaid(amountPaid);
        invoice.setPendingBalance(pendingBalance);
        invoice.setNotes(notes);
        invoice.setTermsAndConditions("Payment due within 30 days. Late payments subject to 1.5% monthly interest.");
        invoice.setUserId(user.getId());
        return invoice;
    }

    private void addInvoiceItem(Invoice invoice, String description, String itemType, int quantity,
                               BigDecimal unitPrice, BigDecimal discountPercentage, String notes) {
        if (invoice.getItems() == null) {
            invoice.setItems(new java.util.ArrayList<>());
        }
        
        InvoiceItem item = new InvoiceItem();
        item.setInvoice(invoice);
        item.setDescription(description);
        item.setItemType(itemType);
        item.setQuantity(quantity);
        item.setUnitPrice(unitPrice);
        item.setDiscountPercentage(discountPercentage);
        item.setNotes(notes);
        item.setUserId(invoice.getUserId());
        
        BigDecimal amount = unitPrice.multiply(new BigDecimal(quantity));
        if (discountPercentage != null && discountPercentage.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal discount = amount.multiply(discountPercentage).divide(new BigDecimal("100"), 2, java.math.RoundingMode.HALF_UP);
            amount = amount.subtract(discount);
        }
        item.setAmount(amount);
        
        invoice.getItems().add(item);
    }

    private void createPayments(List<Invoice> invoices, User user) {
        LocalDateTime now = LocalDateTime.now();

        // Payment for Invoice 1 (full payment)
        Payment payment1 = new Payment();
        payment1.setInvoice(invoices.get(0));
        payment1.setAmount(new BigDecimal("15000"));
        payment1.setPaymentDate(now.minusMonths(1).minusDays(10));
        payment1.setPaymentMethod(PaymentMethod.BANK_TRANSFER);
        payment1.setReferenceNumber("TRF-12345");
        payment1.setNotes("Full payment for invoice INV-2024-001");
        payment1.setUserId(user.getId());
        payment1.setReceiptUrl("https://storage.quiipi.com/receipts/trf-12345.pdf");

        // Payment for Invoice 2 (partial)
        Payment payment2 = new Payment();
        payment2.setInvoice(invoices.get(1));
        payment2.setAmount(new BigDecimal("5000"));
        payment2.setPaymentDate(now.minusWeeks(2));
        payment2.setPaymentMethod(PaymentMethod.CREDIT_CARD);
        payment2.setReferenceNumber("CC-67890");
        payment2.setNotes("Partial payment - credit card");
        payment2.setUserId(user.getId());

        // Payment for Invoice 6 (full payment)
        Payment payment3 = new Payment();
        payment3.setInvoice(invoices.get(5));
        payment3.setAmount(new BigDecimal("8640"));
        payment3.setPaymentDate(now.minusDays(1));
        payment3.setPaymentMethod(PaymentMethod.PAYPAL);
        payment3.setReferenceNumber("PP-54321");
        payment3.setNotes("Full payment via PayPal");
        payment3.setUserId(user.getId());

        paymentRepository.saveAll(Arrays.asList(payment1, payment2, payment3));
    }

    private void createNotifications(User user, List<Project> projects, List<Subscription> subscriptions) {
        LocalDateTime now = LocalDateTime.now();

        // Notification 1: Subscription expiry (unread)
        Notification notif1 = new Notification();
        notif1.setUserId(user.getId());
        notif1.setType(NotificationType.SUBSCRIPTION_EXPIRY);
        notif1.setTitle("Domain Expiring Soon");
        notif1.setMessage("techcorp.com domain will expire in 30 days. Please renew to avoid service interruption.");
        notif1.setRelatedEntityId(subscriptions.get(0).getId());
        notif1.setRelatedEntityType("SUBSCRIPTION");
        notif1.setRead(false);
        notif1.setEmailSent(false);
        notif1.setCreatedAt(now.minusDays(1));
        notif1.setUpdatedAt(now.minusDays(1));

        // Notification 2: Hosting expiry (unread)
        Notification notif2 = new Notification();
        notif2.setUserId(user.getId());
        notif2.setType(NotificationType.SUBSCRIPTION_EXPIRY);
        notif2.setTitle("Hosting Service Expiring");
        notif2.setMessage("AWS EC2 instance for Startup Labs expires in 7 days. Take action to avoid downtime.");
        notif2.setRelatedEntityId(subscriptions.get(6).getId());
        notif2.setRelatedEntityType("SUBSCRIPTION");
        notif2.setRead(false);
        notif2.setEmailSent(true);
        notif2.setCreatedAt(now);
        notif2.setUpdatedAt(now);

        // Notification 3: Project deadline (unread)
        Notification notif3 = new Notification();
        notif3.setUserId(user.getId());
        notif3.setType(NotificationType.PROJECT_DEADLINE);
        notif3.setTitle("Project Deadline Approaching");
        notif3.setMessage("Website migration project for Digital Dynamics is due in 14 days.");
        notif3.setRelatedEntityId(projects.get(2).getId());
        notif3.setRelatedEntityType("PROJECT");
        notif3.setRead(false);
        notif3.setEmailSent(false);
        notif3.setCreatedAt(now.minusDays(2));
        notif3.setUpdatedAt(now.minusDays(2));

        // Notification 4: Overdue project (unread)
        Notification notif4 = new Notification();
        notif4.setUserId(user.getId());
        notif4.setType(NotificationType.PROJECT_DEADLINE);
        notif4.setTitle("Project Overdue");
        notif4.setMessage("Brand redesign project for Creative Minds Agency is overdue by 7 days.");
        notif4.setRelatedEntityId(projects.get(4).getId());
        notif4.setRelatedEntityType("PROJECT");
        notif4.setRead(false);
        notif4.setEmailSent(true);
        notif4.setCreatedAt(now.minusWeeks(1));
        notif4.setUpdatedAt(now.minusWeeks(1));

        // Notification 5: Invoice overdue (read)
        Notification notif5 = new Notification();
        notif5.setUserId(user.getId());
        notif5.setType(NotificationType.INVOICE_OVERDUE);
        notif5.setTitle("Invoice Overdue");
        notif5.setMessage("Invoice INV-2024-004 for Creative Minds Agency is overdue by 7 days. Amount due: $18,000");
        notif5.setRelatedEntityId(projects.get(4).getId());
        notif5.setRelatedEntityType("INVOICE");
        notif5.setRead(true);
        notif5.setReadAt(now.minusDays(1));
        notif5.setEmailSent(true);
        notif5.setCreatedAt(now.minusWeeks(1));
        notif5.setUpdatedAt(now.minusDays(1));

        // Notification 6: Subscription expired (unread)
        Notification notif6 = new Notification();
        notif6.setUserId(user.getId());
        notif6.setType(NotificationType.SUBSCRIPTION_EXPIRY);
        notif6.setTitle("Subscription Expired");
        notif6.setMessage("Domain 'old-domain.com' has expired. Renewal required to restore service.");
        notif6.setRelatedEntityId(subscriptions.get(4).getId());
        notif6.setRelatedEntityType("SUBSCRIPTION");
        notif6.setRead(false);
        notif6.setEmailSent(true);
        notif6.setCreatedAt(now.minusMonths(1));
        notif6.setUpdatedAt(now.minusMonths(1));

        // Notification 7: New subscription (read)
        Notification notif7 = new Notification();
        notif7.setUserId(user.getId());
        notif7.setType(NotificationType.SUBSCRIPTION_EXPIRY);
        notif7.setTitle("New Subscription Added");
        notif7.setMessage("GitHub Enterprise subscription has been added for TechCorp Solutions.");
        notif7.setRelatedEntityId(subscriptions.get(7).getId());
        notif7.setRelatedEntityType("SUBSCRIPTION");
        notif7.setRead(true);
        notif7.setReadAt(now.minusDays(5));
        notif7.setEmailSent(false);
        notif7.setCreatedAt(now.minusMonths(2));
        notif7.setUpdatedAt(now.minusDays(5));

        notificationRepository.saveAll(Arrays.asList(notif1, notif2, notif3, notif4, notif5, notif6, notif7));
    }
}