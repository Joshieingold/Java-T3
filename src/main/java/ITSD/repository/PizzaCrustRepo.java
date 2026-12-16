package ITSD.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ITSD.entity.PizzaCrust;

public interface PizzaCrustRepo extends JpaRepository<PizzaCrust, Integer> {
}