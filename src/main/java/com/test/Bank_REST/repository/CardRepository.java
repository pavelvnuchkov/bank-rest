package com.test.Bank_REST.repository;

import com.test.Bank_REST.entity.Card;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CardRepository extends JpaRepository<Card, Integer> {


    List<Card> findAllByClient_Id(Integer id);


    Optional<Card> findByClient_IdAndNumberCard(Integer integer, Long numberCard);

    Optional<Card> findByNumberCard(Long numberCard);

    @Query("SELECT c FROM Card c WHERE c.client.id = ?1 ORDER BY c.id OFFSET ?2 FETCH FIRST ?3 ROW ONLY")
    List<Card> findAllByCardPage(Integer id, Integer page, Integer limit);
}
