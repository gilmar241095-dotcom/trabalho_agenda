package com.example.agenda.service;

import com.example.agenda.model.Cliente;
import com.example.agenda.util.HibernateUtil;
import org.hibernate.Session;

public class ClienteService {
    public Cliente save(Cliente cliente) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            var tx = session.beginTransaction();
            session.save(cliente);
            tx.commit();
            return cliente;
        }
    }
}
