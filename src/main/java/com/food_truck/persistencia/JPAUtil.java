package com.food_truck.persistencia;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class JPAUtil {

    private static EntityManagerFactory factory;

    private JPAUtil() {
    }

    // Criada no primeiro uso para que uma falha no banco possa ser tratada por quem chamou.
    public static synchronized EntityManagerFactory getFactory() {
        if (factory == null) {
            factory = Persistence.createEntityManagerFactory("foodtruckPU");
        }
        return factory;
    }

    public static synchronized void fecharConexao() {
        if (factory != null && factory.isOpen()) {
            factory.close();
        }
    }
}
