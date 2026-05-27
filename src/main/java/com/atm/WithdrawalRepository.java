package com.atm;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WithdrawalRepository extends JpaRepository<WithdrawalEntity, Long> {

    List<WithdrawalEntity> findByAccount_IdOrderByCreatedAtDesc(Long accountId);

    List<WithdrawalEntity> findAllByOrderByCreatedAtDesc();

    void deleteByAccount_Id(Long accountId);

    Optional<WithdrawalEntity> findByIdAndAccount_Id(Long id, Long accountId);
}
