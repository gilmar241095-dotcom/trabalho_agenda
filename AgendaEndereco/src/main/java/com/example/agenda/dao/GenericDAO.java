package com.example.agenda.dao;

import org.hibernate.Session;
import org.hibernate.Transaction;
import com.example.agenda.util.HibernateUtil;

public class GenericDAO {
    public static <T> void save(T entity) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.save(entity);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        }
    }
}
