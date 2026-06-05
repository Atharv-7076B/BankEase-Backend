package com.bankease.Repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bankease.Domain.TransactionType;
import com.bankease.Model.Transaction;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, String>, JpaSpecificationExecutor<Transaction> {
	List<Transaction> findByAccountNumberAndTimestampBetweenOrderByTimestampDesc(
			Long accountNumber,
			LocalDateTime start,
			LocalDateTime end
	);
	List<Transaction> findByAccountNumber(Long accountNumber);
	List<Transaction> findTop10ByTypeInOrderByTimestampDesc(List<TransactionType> types);

	@Query("""
			SELECT t
			FROM Transaction t
			WHERE t.type IN :types
			ORDER BY t.createdAt DESC, t.sequence DESC
			""")
	List<Transaction> findRecentByTypesOrderByCreatedAtDescSequenceDesc(
			@Param("types") List<TransactionType> types,
			Pageable pageable);

	@Query("""
			SELECT COALESCE(SUM(t.amount), 0)
			FROM Transaction t
			WHERE t.type IN :types
			AND t.timestamp >= :start
			AND t.timestamp < :end
			""")
	Double sumAmountByTypesAndTimestampRange(
			@Param("types") List<TransactionType> types,
			@Param("start") LocalDateTime start,
			@Param("end") LocalDateTime end);

	@Query("""
			SELECT COUNT(t)
			FROM Transaction t
			WHERE t.timestamp >= :start
			AND t.timestamp < :end
			""")
	Long countByTimestampRange(
			@Param("start") LocalDateTime start,
			@Param("end") LocalDateTime end);

	@Query("""
			SELECT FUNCTION('DATE_FORMAT', t.timestamp, '%Y-%m') AS month,
			COUNT(t)
			FROM Transaction t
			WHERE t.timestamp IS NOT NULL
			GROUP BY FUNCTION('DATE_FORMAT', t.timestamp, '%Y-%m')
			ORDER BY month
			""")
	List<Object[]> getTransactionsGroupedByMonth();

	@Query("""
			SELECT FUNCTION('DATE_FORMAT', t.timestamp, '%Y-%m') AS month,
			COALESCE(SUM(t.amount), 0)
			FROM Transaction t
			WHERE t.timestamp IS NOT NULL
			AND t.type IN :types
			GROUP BY FUNCTION('DATE_FORMAT', t.timestamp, '%Y-%m')
			ORDER BY month
			""")
	List<Object[]> getAmountGroupedByMonthForTypes(@Param("types") List<TransactionType> types);

	List<Transaction> findTop10ByOrderByTimestampDesc();

	@Query("""
			SELECT t
			FROM Transaction t
			WHERE t.timestamp >= :since
			AND t.type = :withdrawType
			AND t.amount >= :withdrawThreshold
			ORDER BY t.timestamp DESC
			""")
	List<Transaction> findAlertTransactions(
			@Param("since") LocalDateTime since,
			@Param("withdrawType") TransactionType withdrawType,
			@Param("withdrawThreshold") Double withdrawThreshold);
}

