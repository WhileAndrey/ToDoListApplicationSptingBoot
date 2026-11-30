package ru.kiselev.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.kiselev.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

}
