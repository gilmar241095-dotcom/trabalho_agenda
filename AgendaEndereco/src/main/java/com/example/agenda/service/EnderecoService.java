package com.example.agenda.service;

import com.example.agenda.model.Endereco;
import com.example.agenda.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.query.Query;

import java.util.Optional;

public class EnderecoService {
    public Optional<Endereco> findByCep(String cep) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Endereco> q = session.createQuery("from Endereco where cep = :cep", Endereco.class);
            q.setParameter("cep", cep);
            return q.uniqueResultOptional();
        } catch (Exception e) {
            throw e;
        }
    }

    public Endereco save(Endereco endereco) {
        try (var session = HibernateUtil.getSessionFactory().openSession()) {
            var tx = session.beginTransaction();
            session.save(endereco);
            tx.commit();
            return endereco;
        }
    }
}
