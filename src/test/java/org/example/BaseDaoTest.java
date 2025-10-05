package org.example;

import org.hibernate.SessionFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.hibernate.service.ServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;

@Testcontainers
public abstract class BaseDaoTest {

    @Container
    protected static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15")
        .withDatabaseName("testdb")
        .withUsername("test")
        .withPassword("test");

    protected static SessionFactory sessionFactory;
    protected static UserDao userDao;
    protected static UserService userService;

    @BeforeAll
    static void beforeAll() {
        System.out.println("🚀 Starting PostgreSQL container...");
        postgres.start();

        System.out.println("📊 Container URL: " + postgres.getJdbcUrl());

        sessionFactory = createSessionFactory();

        userDao = new UserDao(sessionFactory);

        userService = new UserService(userDao);

        System.out.println("✅ Test database and UserDao initialized successfully");
    }

    @AfterAll
    static void afterAll() {
        System.out.println("🛑 Shutting down test database...");
        if (sessionFactory != null) {
            sessionFactory.close();
        }
    }

    private static SessionFactory createSessionFactory() {
        try {
            Configuration configuration = new Configuration();
            configuration.addAnnotatedClass(User.class);
            configuration.setProperty("hibernate.connection.driver_class", "org.postgresql.Driver");
            configuration.setProperty("hibernate.connection.url", postgres.getJdbcUrl());
            configuration.setProperty("hibernate.connection.username", postgres.getUsername());
            configuration.setProperty("hibernate.connection.password", postgres.getPassword());
            configuration.setProperty("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
            configuration.setProperty("hibernate.show_sql", "true");
            configuration.setProperty("hibernate.format_sql", "true");
            configuration.setProperty("hibernate.hbm2ddl.auto", "create-drop");
            configuration.setProperty("hibernate.connection.pool_size", "2");
            configuration.setProperty("hibernate.cache.use_second_level_cache", "false");
            configuration.setProperty("hibernate.cache.use_query_cache", "false");

            ServiceRegistry serviceRegistry = new StandardServiceRegistryBuilder()
                .applySettings(configuration.getProperties())
                .build();

            return configuration.buildSessionFactory(serviceRegistry);

        } catch (Exception e) {
            System.err.println("Failed to create SessionFactory: " + e.getMessage());
            throw new RuntimeException("Failed to create SessionFactory", e);
        }
    }

    @BeforeEach
    void cleanDatabase() {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            session.createMutationQuery("DELETE FROM User").executeUpdate();
            transaction.commit();
            System.out.println("Database cleaned for test");
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            throw new RuntimeException("Failed to clean database", e);
        }
    }

    protected UserDao getUserDao() {
        return userDao;
    }

    protected SessionFactory getSessionFactory() {
        return sessionFactory;
    }

    protected UserService getUserService() {
        return userService;
    }
}
