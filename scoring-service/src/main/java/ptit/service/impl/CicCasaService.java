package ptit.service.impl;

import org.springframework.stereotype.Service;
import ptit.entity.CicCasaFetchRequest;
import ptit.entity.CicCasaResponse;
import ptit.service.ICicCasa;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
public class CicCasaService implements ICicCasa {

    private static final String[] DEBT_GROUPS = {
            "NHOM_1", "NHOM_1", "NHOM_1", "NHOM_1",
            "NHOM_2", "NHOM_3"
    };

    private static final String[] ACCOUNT_STATUSES = {
            "ACTIVE", "ACTIVE", "ACTIVE", "DORMANT"
    };


    @Override
    public CicCasaResponse fetchCicCasa(CicCasaFetchRequest request) {
        String customerKey = resolveCustomerKey(request);
        long seed = toDeterministicSeed(customerKey);
        Random random = new Random(seed);

        CicCasaResponse response = new CicCasaResponse();
        response.setLegalDocNumber(request.getLegalDocNumber());
        response.setCif(request.getCif() != null ? request.getCif() : generateMockCif(random));
        response.setFetchedAt(LocalDateTime.now());

        response.setCic(buildMockCic(random, customerKey));
        response.setCasa(buildMockCasa(random, customerKey));

        return response;
    }

    private String resolveCustomerKey(CicCasaFetchRequest request) {
        if (request != null && request.getLegalDocNumber() != null && !request.getLegalDocNumber().trim().isEmpty()) {
            return request.getLegalDocNumber().trim().toUpperCase();
        }
        if (request != null && request.getCif() != null && !request.getCif().trim().isEmpty()) {
            return "CIF:" + request.getCif().trim().toUpperCase();
        }
        if (request != null && request.getApplicationId() != null && !request.getApplicationId().trim().isEmpty()) {
            return "APP:" + request.getApplicationId().trim().toUpperCase();
        }
        throw new IllegalArgumentException("Thiếu số chứng từ pháp lý (legalDocNumber) để kéo thông tin CIC/CASA.");
    }

    private CicCasaResponse.CicSummaryDto buildMockCic(Random random, String customerKey) {
        CicCasaResponse.CicSummaryDto cic = new CicCasaResponse.CicSummaryDto();
        cic.setStatus("SUCCESS");

        // Điểm tín dụng CIC giả lập trong khoảng 450 - 820
        int score = 450 + random.nextInt(371);
        cic.setCreditScore(String.valueOf(score));

        String debtGroup = DEBT_GROUPS[random.nextInt(DEBT_GROUPS.length)];
        cic.setHighestDebtGroup(debtGroup);

        int institutionCount = 1 + random.nextInt(5); // 1 - 5 TCTD
        cic.setInstitutionCount(institutionCount);

        // Tổng dư nợ: 0 đến 2.5 tỷ VND (làm tròn theo nghìn đồng)
        BigDecimal totalDebt = randomMoney(random, 0L, 2_500_000_000L);
        cic.setTotalDebt(totalDebt);

        // Nợ quá hạn: nếu nhóm 1 thì 0, nếu nhóm >= 2 thì có thể > 0
        BigDecimal overdue = BigDecimal.ZERO.setScale(0, RoundingMode.HALF_UP);
        if (!"NHOM_1".equals(debtGroup) && random.nextBoolean()) {
            long maxOverdue = Math.max(1_000_000L, totalDebt.longValue() / 5);
            overdue = randomMoney(random, 500_000L, maxOverdue);
        }
        cic.setOverdueAmount(overdue);

        // Ngày báo cáo CIC cố định theo khách hàng (trong vòng 30 ngày gần đây theo seed)
        int daysAgo = 1 + random.nextInt(30);
        cic.setReportDate(LocalDateTime.now().minusDays(daysAgo).toLocalDate().toString());
        cic.setNote("Dữ liệu giả lập đồng nhất theo giấy tờ: " + customerKey);

        return cic;
    }

    private CicCasaResponse.CasaSummaryDto buildMockCasa(Random random, String customerKey) {
        CicCasaResponse.CasaSummaryDto casa = new CicCasaResponse.CasaSummaryDto();
        casa.setStatus("SUCCESS");

        int accountCount = 1 + random.nextInt(3); // 1 - 3 tài khoản
        casa.setAccountCount(accountCount);

        List<CicCasaResponse.CasaAccountItemDto> accounts = new ArrayList<>();
        BigDecimal totalBalance = BigDecimal.ZERO;

        long baseNum = Math.abs(toDeterministicSeed("ACCT_" + customerKey)) % 9_000_000_000L + 1_000_000_000L;

        for (int i = 0; i < accountCount; i++) {
            CicCasaResponse.CasaAccountItemDto item = new CicCasaResponse.CasaAccountItemDto();
            item.setAccountNumber(String.valueOf(baseNum + i));
            item.setCurrency("VND");

            BigDecimal balance = randomMoney(random, 500_000L, 350_000_000L);
            item.setCurrentBalance(balance);
            item.setAccountStatus(ACCOUNT_STATUSES[random.nextInt(ACCOUNT_STATUSES.length)]);

            totalBalance = totalBalance.add(balance);
            accounts.add(item);
        }

        casa.setAccounts(accounts);
        casa.setTotalBalance(totalBalance);

        BigDecimal avg3m = randomMoney(random, 1_000_000L, 300_000_000L);
        BigDecimal avg6m = randomMoney(random, 1_000_000L, 300_000_000L);
        BigDecimal monthlyInflowAvg = randomMoney(random, 8_000_000L, 120_000_000L);

        casa.setAvgBalance3m(avg3m);
        casa.setAvgBalance6m(avg6m);
        casa.setMonthlyInflowAvg(monthlyInflowAvg);

        return casa;
    }

    private String generateMockCif(Random random) {
        long cifNum = 100_000_000L + (Math.abs(random.nextLong()) % 899_999_999L);
        return String.valueOf(cifNum);
    }

    private BigDecimal randomMoney(Random random, long minVnd, long maxVnd) {
        if (maxVnd <= minVnd) {
            return BigDecimal.valueOf(minVnd);
        }
        long span = maxVnd - minVnd;
        long raw = minVnd + (Math.abs(random.nextLong()) % (span + 1));
        long roundedThousand = (raw / 1000L) * 1000L;
        return BigDecimal.valueOf(roundedThousand);
    }

    private long toDeterministicSeed(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            long seed = 0L;
            for (int i = 0; i < 8; i++) {
                seed = (seed << 8) | (hash[i] & 0xFFL);
            }
            return seed;
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Không khởi tạo được SHA-256", e);
        }
    }

}
