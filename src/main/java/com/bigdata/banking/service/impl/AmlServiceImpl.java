package com.bigdata.banking.service.impl;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ParameterizedPreparedStatementSetter;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bigdata.banking.dto.request.AmlSimulationRequest;
import com.bigdata.banking.dto.response.AmlGraphResponse;
import com.bigdata.banking.dto.response.AmlNodeResponse;
import com.bigdata.banking.dto.response.AmlSimulationResponse;
import com.bigdata.banking.entity.AccountEntity;
import com.bigdata.banking.entity.AmlNodeAnalysisEntity;
import com.bigdata.banking.entity.TransactionEntity;
import com.bigdata.banking.entity.UserEntity;
import com.bigdata.banking.enums.Role;
import com.bigdata.banking.enums.TransactionStatus;
import com.bigdata.banking.enums.TransactionType;
import com.bigdata.banking.enums.UserStatus;
import com.bigdata.banking.repository.AccountRepository;
import com.bigdata.banking.repository.AmlNodeAnalysisRepository;
import com.bigdata.banking.repository.TransactionRepository;
import com.bigdata.banking.repository.UserRepository;
import com.bigdata.banking.service.AmlService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AmlServiceImpl implements AmlService {
    private static final String DEMO_PREFIX = "aml_demo_";
    private static final BigDecimal DEMO_BALANCE = new BigDecimal("1000000000.00");
    private static final String INSERT_TRANSACTION = """
            INSERT INTO transactions (transaction_code, from_account_id, to_account_id, amount, type, created_at, description, status)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final AmlNodeAnalysisRepository analysisRepository;
    private final JdbcTemplate jdbcTemplate;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public AmlSimulationResponse simulate(AmlSimulationRequest request) {
        int normalCount = request == null || request.normalTxCount() == null ? 2000 : request.normalTxCount();
        if (normalCount < 0 || normalCount > 200000) {
            throw new IllegalArgumentException("normalTxCount phải nằm trong khoảng 0 đến 200000");
        }

        List<AccountEntity> demoAccounts = ensureDemoAccounts();
        BigDecimal funding = DEMO_BALANCE.add(BigDecimal.valueOf(normalCount).multiply(new BigDecimal("1000")));
        Map<Long, BigDecimal> balances = new HashMap<>();
        for (AccountEntity account : demoAccounts) {
            BigDecimal balance = account.getBalance().max(funding);
            account.setBalance(balance);
            balances.put(account.getId(), balance);
        }

        List<SimulatedTransfer> transfers = new ArrayList<>(normalCount + 128);
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (int index = 0; index < normalCount; index++) {
            int source = random.nextInt(demoAccounts.size());
            int target = random.nextInt(demoAccounts.size() - 1);
            if (target >= source) target++;
            addTransfer(transfers, balances, demoAccounts.get(source), demoAccounts.get(target),
                    BigDecimal.valueOf(random.nextLong(50, 1001)), "Simulated normal transfer");
        }

        boolean patterns = request == null || request.includeLaunderingPatterns() == null
                || request.includeLaunderingPatterns();
        if (patterns) addPatterns(transfers, balances, demoAccounts);

        jdbcTemplate.batchUpdate(INSERT_TRANSACTION, transfers, 500,
                (ParameterizedPreparedStatementSetter<SimulatedTransfer>) (statement, transfer) -> {
                    statement.setString(1, "TXN-AML-" + UUID.randomUUID());
                    statement.setLong(2, transfer.from().getId());
                    statement.setLong(3, transfer.to().getId());
                    statement.setBigDecimal(4, transfer.amount());
                    statement.setString(5, TransactionType.TRANSFER.name());
                    statement.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));
                    statement.setString(7, transfer.description());
                    statement.setString(8, TransactionStatus.COMPLETED.name());
                });
                demoAccounts.forEach(account -> account.setBalance(balances.get(account.getId())));
        accountRepository.saveAll(demoAccounts);
        return new AmlSimulationResponse(transfers.size(), demoAccounts.size(),
                "Đã tạo giao dịch mô phỏng; số dư tài khoản demo đã được cập nhật.");
    }

    @Override
    @Transactional
    public int runPageRank() {
        List<AccountEntity> accounts = accountRepository.findAll();
        List<TransactionEntity> transactions = graphTransactions();
        Map<Long, AccountEntity> accountsById = new LinkedHashMap<>();
        accounts.forEach(account -> accountsById.put(account.getId(), account));
        Map<Long, Set<Long>> incoming = new HashMap<>();
        Map<Long, Set<Long>> outgoing = new HashMap<>();
        Map<Long, BigDecimal> totalReceived = new HashMap<>();
        Map<Long, BigDecimal> totalSent = new HashMap<>();
        Map<Long, Map<Long, BigDecimal>> weights = new HashMap<>();

        for (TransactionEntity transaction : transactions) {
            long source = transaction.getFromAccount().getId();
            long target = transaction.getToAccount().getId();
            if (!accountsById.containsKey(source) || !accountsById.containsKey(target)) continue;
            BigDecimal amount = transaction.getAmount();
            outgoing.computeIfAbsent(source, ignored -> new HashSet<>()).add(target);
            incoming.computeIfAbsent(target, ignored -> new HashSet<>()).add(source);
            totalSent.merge(source, amount, BigDecimal::add);
            totalReceived.merge(target, amount, BigDecimal::add);
            weights.computeIfAbsent(source, ignored -> new HashMap<>()).merge(target, amount, BigDecimal::add);
        }

        Map<Long, Double> scores = calculatePageRank(accountsById.keySet(), weights, totalSent);
        Set<Long> cycleNodes = findCycleNodes(weights);
        LocalDateTime analyzedAt = LocalDateTime.now();
        List<AmlNodeAnalysisEntity> analyses = new ArrayList<>(accounts.size());
        for (Long accountId : accountsById.keySet()) {
            int inDegree = incoming.getOrDefault(accountId, Set.of()).size();
            int outDegree = outgoing.getOrDefault(accountId, Set.of()).size();
            BigDecimal received = totalReceived.getOrDefault(accountId, BigDecimal.ZERO);
            BigDecimal sent = totalSent.getOrDefault(accountId, BigDecimal.ZERO);
            AmlNodeAnalysisEntity analysis = analysisRepository.findById(accountId).orElseGet(AmlNodeAnalysisEntity::new);
            analysis.setAccountId(accountId);
            analysis.setPagerankScore(scores.getOrDefault(accountId, 0.0));
            analysis.setInDegree(inDegree);
            analysis.setOutDegree(outDegree);
            analysis.setTotalReceived(received);
            analysis.setTotalSent(sent);
            analysis.setRiskLabel(riskLabel(accountId, inDegree, outDegree, received, sent, cycleNodes));
            analysis.setAnalyzedAt(analyzedAt);
            analyses.add(analysis);
        }
        analysisRepository.saveAll(analyses);
        return analyses.size();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AmlNodeResponse> getTopNodes(int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 100));
        return toNodeResponses(analysisRepository.findAllByOrderByPagerankScoreDesc().stream()
                .limit(safeLimit).toList());
    }

    @Override
    @Transactional(readOnly = true)
    public AmlGraphResponse getGraph(int topN, int depth) {
        List<AmlNodeAnalysisEntity> ranked = analysisRepository.findAllByOrderByPagerankScoreDesc();
        int rootCount = Math.max(1, Math.min(topN, 50));
        int maxDepth = Math.max(0, Math.min(depth, 4));
        Set<Long> selected = new HashSet<>();
        ArrayDeque<NodeDepth> queue = new ArrayDeque<>();
        for (AmlNodeAnalysisEntity analysis : ranked.stream().limit(rootCount).toList()) {
            selected.add(analysis.getAccountId());
            queue.add(new NodeDepth(analysis.getAccountId(), 0));
        }

        List<TransactionEntity> transactions = graphTransactions();
        Map<Long, Set<Long>> neighbors = new HashMap<>();
        for (TransactionEntity transaction : transactions) {
            long source = transaction.getFromAccount().getId();
            long target = transaction.getToAccount().getId();
            neighbors.computeIfAbsent(source, ignored -> new HashSet<>()).add(target);
            neighbors.computeIfAbsent(target, ignored -> new HashSet<>()).add(source);
        }
        while (!queue.isEmpty()) {
            NodeDepth current = queue.removeFirst();
            if (current.depth() >= maxDepth) continue;
            for (Long neighbor : neighbors.getOrDefault(current.accountId(), Set.of())) {
                if (selected.add(neighbor)) queue.addLast(new NodeDepth(neighbor, current.depth() + 1));
            }
        }

        Map<Long, AmlNodeAnalysisEntity> analysisById = new HashMap<>();
        ranked.forEach(analysis -> analysisById.put(analysis.getAccountId(), analysis));
        List<AmlNodeResponse> nodes = toNodeResponses(selected.stream().map(analysisById::get)
                .filter(java.util.Objects::nonNull).toList());
        Map<EdgeKey, EdgeAggregate> edgeTotals = new HashMap<>();
        for (TransactionEntity transaction : transactions) {
            long source = transaction.getFromAccount().getId();
            long target = transaction.getToAccount().getId();
            if (selected.contains(source) && selected.contains(target)) {
                edgeTotals.computeIfAbsent(new EdgeKey(source, target), ignored -> new EdgeAggregate())
                        .add(transaction.getAmount());
            }
        }
        List<AmlGraphResponse.Edge> edges = edgeTotals.entrySet().stream()
                .map(entry -> new AmlGraphResponse.Edge(entry.getKey().source(), entry.getKey().target(),
                        entry.getValue().amount, entry.getValue().count))
                .sorted(Comparator.comparingLong(AmlGraphResponse.Edge::source)
                        .thenComparingLong(AmlGraphResponse.Edge::target)).toList();
        return new AmlGraphResponse(nodes, edges);
    }

    private List<AccountEntity> ensureDemoAccounts() {
        List<AccountEntity> demo = accountRepository.findAll().stream()
                .filter(account -> account.getUser().getUsername().startsWith(DEMO_PREFIX)).toList();
        List<AccountEntity> result = new ArrayList<>(demo);
        for (int index = result.size(); index < 24; index++) {
            String username = DEMO_PREFIX + UUID.randomUUID().toString().substring(0, 8);
            UserEntity user = UserEntity.builder().username(username)
                    .password(passwordEncoder.encode("Demo123!"))
                    .email(username + "@example.test").fullName("AML Demo " + (index + 1))
                    .phone(generatePhone()).role(Role.USER).status(UserStatus.ACTIVE)
                    .transferPin(passwordEncoder.encode("1234")).build();
            user = userRepository.save(user);
            AccountEntity account = AccountEntity.builder().user(user)
                    .accountNumber(generateAccountNumber()).balance(DEMO_BALANCE)
                    .status(UserStatus.ACTIVE).build();
            result.add(accountRepository.save(account));
        }
        return result;
    }

    private List<TransactionEntity> graphTransactions() {
        return transactionRepository.findGraphTransactions(TransactionStatus.COMPLETED, TransactionStatus.SUCCESS);
    }

    private String generatePhone() {
        String phone;
        do {
            phone = "9" + String.format("%011d", ThreadLocalRandom.current().nextLong(1_000_000_000L));
        } while (userRepository.existsByPhone(phone));
        return phone;
    }

    private String generateAccountNumber() {
        String accountNumber;
        do {
            accountNumber = String.valueOf(ThreadLocalRandom.current().nextLong(1_000_000_000L, 10_000_000_000L));
        } while (accountRepository.existsByAccountNumber(accountNumber));
        return accountNumber;
    }

    private void addPatterns(List<SimulatedTransfer> transfers, Map<Long, BigDecimal> balances,
            List<AccountEntity> accounts) {
        for (int smurf = 0; smurf < 8; smurf++) {
            for (int split = 0; split < 4; split++) {
                AccountEntity mule = accounts.get(8 + (smurf + split) % 4);
                addTransfer(transfers, balances, accounts.get(smurf), mule, new BigDecimal("250000.00"),
                        "AML layering: smurf split");
            }
        }
        for (int mule = 0; mule < 4; mule++) {
            addTransfer(transfers, balances, accounts.get(8 + mule), accounts.get(12), new BigDecimal("1000000.00"),
                    "AML layering: mule to hub");
            addTransfer(transfers, balances, accounts.get(8 + mule), accounts.get(13), new BigDecimal("1000000.00"),
                    "AML layering: mule to hub");
        }
        for (int round = 0; round < 10; round++) {
            for (int cycle = 0; cycle < 3; cycle++) {
                addTransfer(transfers, balances, accounts.get(14 + cycle), accounts.get(14 + (cycle + 1) % 3),
                        new BigDecimal("25000000.00"), "AML cycle pattern");
            }
        }
    }

    private void addTransfer(List<SimulatedTransfer> transfers, Map<Long, BigDecimal> balances,
            AccountEntity from, AccountEntity to, BigDecimal amount, String description) {
        balances.merge(from.getId(), BigDecimal.ZERO, (balance, ignored) -> balance.subtract(amount));
        balances.merge(to.getId(), amount, BigDecimal::add);
        transfers.add(new SimulatedTransfer(from, to, amount, description));
    }

    private Map<Long, Double> calculatePageRank(Set<Long> accountIds,
            Map<Long, Map<Long, BigDecimal>> weights, Map<Long, BigDecimal> totalsSent) {
        Map<Long, Double> scores = new HashMap<>();
        if (accountIds.isEmpty()) return scores;
        double initial = 1.0 / accountIds.size();
        for (Long accountId : accountIds) scores.put(accountId, initial);
        double damping = 0.85;
        for (int iteration = 0; iteration < 40; iteration++) {
            double dangling = accountIds.stream()
                    .filter(id -> totalsSent.getOrDefault(id, BigDecimal.ZERO).signum() == 0)
                    .mapToDouble(scores::get).sum();
            Map<Long, Double> next = new HashMap<>();
            double base = (1.0 - damping) / accountIds.size() + damping * dangling / accountIds.size();
            accountIds.forEach(id -> next.put(id, base));
            for (var source : weights.entrySet()) {
                double sourceScore = scores.getOrDefault(source.getKey(), 0.0);
                double sent = totalsSent.getOrDefault(source.getKey(), BigDecimal.ZERO).doubleValue();
                if (sent <= 0) continue;
                for (var edge : source.getValue().entrySet()) {
                    next.merge(edge.getKey(), damping * sourceScore * edge.getValue().doubleValue() / sent, Double::sum);
                }
            }
            scores = next;
        }
        return scores;
    }

    private Set<Long> findCycleNodes(Map<Long, Map<Long, BigDecimal>> weights) {
        Set<Long> cycleNodes = new HashSet<>();
        BigDecimal threshold = new BigDecimal("1000000.00");
        for (var first : weights.entrySet()) {
            for (var firstEdge : first.getValue().entrySet()) {
                if (firstEdge.getValue().compareTo(threshold) < 0) continue;
                long second = firstEdge.getKey();
                for (var secondEdge : weights.getOrDefault(second, Map.of()).entrySet()) {
                    if (secondEdge.getValue().compareTo(threshold) < 0) continue;
                    long third = secondEdge.getKey();
                    BigDecimal closingAmount = weights.getOrDefault(third, Map.of())
                            .getOrDefault(first.getKey(), BigDecimal.ZERO);
                    if (third != first.getKey() && closingAmount.compareTo(threshold) >= 0) {
                        cycleNodes.add(first.getKey());
                        cycleNodes.add(second);
                        cycleNodes.add(third);
                    }
                }
            }
        }
        return cycleNodes;
    }

    private String riskLabel(long accountId, int inDegree, int outDegree, BigDecimal received,
            BigDecimal sent, Set<Long> cycleNodes) {
        if (cycleNodes.contains(accountId)) return "CYCLE_SUSPECT";
        if (inDegree >= 2 && outDegree >= 1 && received.compareTo(new BigDecimal("1000000.00")) >= 0
            && received.compareTo(sent.multiply(new BigDecimal("0.75"))) >= 0) {
            return "LAYERING_MULE";
        }
        if ((inDegree >= 4 && outDegree <= 2 && received.compareTo(new BigDecimal("3000000.00")) >= 0)
                || (inDegree >= 2 && outDegree == 0 && received.compareTo(new BigDecimal("25000000.00")) >= 0)) {
            return "CENTRAL_HUB";
        }
        return "NORMAL";
    }

    private List<AmlNodeResponse> toNodeResponses(List<AmlNodeAnalysisEntity> analyses) {
        Map<Long, AccountEntity> accounts = new HashMap<>();
        accountRepository.findAllById(analyses.stream().map(AmlNodeAnalysisEntity::getAccountId).toList())
                .forEach(account -> accounts.put(account.getId(), account));
        return analyses.stream().map(analysis -> {
            AccountEntity account = accounts.get(analysis.getAccountId());
            if (account == null) return null;
            return new AmlNodeResponse(account.getId(), account.getAccountNumber(), account.getUser().getFullName(),
                    account.getUser().getUsername(), account.getUser().getId(), analysis.getPagerankScore(),
                    analysis.getInDegree(), analysis.getOutDegree(), analysis.getTotalReceived(),
                    analysis.getTotalSent(), analysis.getRiskLabel(), analysis.getAnalyzedAt());
        }).filter(java.util.Objects::nonNull).toList();
    }

    private record SimulatedTransfer(AccountEntity from, AccountEntity to, BigDecimal amount, String description) {}
    private record NodeDepth(long accountId, int depth) {}
    private record EdgeKey(long source, long target) {}

    private static final class EdgeAggregate {
        private BigDecimal amount = BigDecimal.ZERO;
        private long count;

        private void add(BigDecimal value) {
            amount = amount.add(value);
            count++;
        }
    }
}