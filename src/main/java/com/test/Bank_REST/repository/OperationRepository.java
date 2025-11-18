package com.test.Bank_REST.repository;

import com.test.Bank_REST.entity.Operation;
import com.test.Bank_REST.entity.StatusOperation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OperationRepository extends JpaRepository<Operation, Integer> {

    List<Operation> findAllByStatusOperation(StatusOperation status);
}
