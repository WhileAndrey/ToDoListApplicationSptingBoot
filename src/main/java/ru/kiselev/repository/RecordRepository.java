package ru.kiselev.dao;

import org.springframework.stereotype.Repository;
import ru.kiselev.entity.Record;
import ru.kiselev.entity.RecordStatus;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import java.util.List;

@Repository
public class RecordDao {
    @PersistenceContext
    private EntityManager entityManager;

    public List<Record> findAllRecords() {
        Query query = entityManager.createQuery(
                "SELECT r FROM Record r ORDER BY r.id ASC"
        );

        List<Record> records = query.getResultList();
        return records;
    }

    public void addRecord(Record record) {
        entityManager.persist(record);
    }


    public void updateRecordStatus(int id, RecordStatus status) {

        Query query = entityManager.createQuery(
                "UPDATE Record SET status = :status WHERE id = :id"
        );

        query.setParameter("id", id);
        query.setParameter("status", status);
        query.executeUpdate();
    }

    public void deleteRecord(int id) {
        Query query = entityManager.createQuery(
                "DELETE FROM Record WHERE id = :id"
        );

        query.setParameter("id", id);
        query.executeUpdate();
    }
}
