package com.neexy.bankapi.repository;

import com.neexy.bankapi.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    @Query("""
            select t
            from Transaction t
            where (t.type = com.neexy.bankapi.enumeration.TransactionType.DEPOSITO
                   and t.destinationAccount.id = :accountId)
               or (t.type = com.neexy.bankapi.enumeration.TransactionType.SAQUE
                   and t.sourceAccount.id = :accountId)
               or (t.type = com.neexy.bankapi.enumeration.TransactionType.TRANSFERENCIA_ENTRADA
                   and t.destinationAccount.id = :accountId)
               or (t.type = com.neexy.bankapi.enumeration.TransactionType.TRANSFERENCIA_SAIDA
                   and t.sourceAccount.id = :accountId)
            order by t.createdAt desc
            """)
    Page<Transaction> findStatementByAccountId(Long accountId, Pageable pageable);
}
