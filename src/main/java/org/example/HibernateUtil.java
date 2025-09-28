package org.example;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.hibernate.service.ServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


public class HibernateUtil {
    private static final Logger logger = LogManager.getLogger(HibernateUtil.class);
    private static SessionFactory sessionFactory;

    static {
        initializeSessionFactory();
    }

    private static void initializeSessionFactory() {
        try {
            logger.info("Initializing Hibernate SessionFactory...");

            try {
                Class.forName("org.postgresql.Driver");
                logger.info("PostgreSQL driver loaded successfully");
            } catch (ClassNotFoundException e) {
                logger.error("PostgreSQL driver not found. Make sure it's in the classpath.");
                throw new RuntimeException("PostgreSQL driver not found", e);
            }

            Configuration configuration = new Configuration();
            configuration.addAnnotatedClass(User.class);
            configuration.configure("hibernate.cfg.xml");
            ServiceRegistry serviceRegistry = new StandardServiceRegistryBuilder()
                .applySettings(configuration.getProperties())
                .build();

            sessionFactory = configuration.buildSessionFactory(serviceRegistry);

            logger.info("Hibernate SessionFactory initialized successfully");

        } catch (Throwable ex) {
            logger.error("Failed to initialize Hibernate SessionFactory: {}", ex.getMessage(), ex);
            throw new RuntimeException("Hibernate initialization failed", ex);
        }
    }

    public static SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            throw new IllegalStateException("SessionFactory is not initialized");
        }
        if (sessionFactory.isClosed()) {
            throw new IllegalStateException("SessionFactory is closed");
        }
        return sessionFactory;
    }


    public static void shutdown() {
        logger.info("Shutting down Hibernate SessionFactory...");
        if (sessionFactory != null && !sessionFactory.isClosed()) {
            sessionFactory.close();
            logger.info("Hibernate SessionFactory closed successfully");
        }
    }
}
