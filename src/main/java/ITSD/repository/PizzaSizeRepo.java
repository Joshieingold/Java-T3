package ITSD.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ITSD.entity.PizzaSize;

public interface PizzaSizeRepo extends JpaRepository<PizzaSize, Integer> {
}