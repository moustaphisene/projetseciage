package moustapha.nfsgroup.demosecuriteiage.repository;

import moustapha.nfsgroup.demosecuriteiage.entities.Customer;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface CustomerRepository extends CrudRepository<Customer, Long> {
    Optional<Customer> findByEmail(String email);
}
