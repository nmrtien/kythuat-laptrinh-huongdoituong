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

/**
 * Tạo dữ liệu CIC/CASA MÔ PHỎNG, thay cho kết nối thật đến CIC và hệ thống lõi ngân hàng.
 * Cùng một khách hàng luôn nhận các chỉ số tài chính giống nhau.
 */
@Service
public class CicCasaService implements ICicCasa {

    /** Các nhóm nợ mô phỏng; NHOM_1 lặp lại nhiều lần để có xác suất cao hơn. */
    private static final String[] DEBT_GROUPS = {
            "NHOM_1", "NHOM_1", "NHOM_1", "NHOM_1",
            "NHOM_2", "NHOM_3"
    };

    /** Các trạng thái tài khoản mô phỏng; ACTIVE có xác suất cao hơn. */
    private static final String[] ACCOUNT_STATUSES = {
            "ACTIVE", "ACTIVE", "ACTIVE", "DORMANT"
    };


    /**
     * Tạo thông tin CIC/CASA cho khách hàng (CN07).
     * @param request số giấy tờ, CIF hoặc mã hồ sơ
     * @return thông tin CIC và CASA mô phỏng
     */
    @Override
    public CicCasaResponse fetchCicCasa(CicCasaFetchRequest request) {
        String customerKey = resolveCustomerKey(request);
        // Hạt giống cố định theo khách hàng nên kết quả lặp lại được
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

    /**
     * Xác định khóa khách hàng theo thứ tự ưu tiên: số giấy tờ, CIF, mã hồ sơ.
     * @throws IllegalArgumentException nếu thiếu cả ba thông tin
     */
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

    /** Tạo thông tin lịch sử tín dụng mô phỏng. */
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

    /** Tạo thông tin tài khoản thanh toán mô phỏng. */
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

    /** Sinh mã CIF 9 chữ số khi yêu cầu không có CIF. */
    private String generateMockCif(Random random) {
        long cifNum = 100_000_000L + (Math.abs(random.nextLong()) % 899_999_999L);
        return String.valueOf(cifNum);
    }

    /** Sinh số tiền trong khoảng cho trước, làm tròn xuống đến nghìn đồng. */
    private BigDecimal randomMoney(Random random, long minVnd, long maxVnd) {
        if (maxVnd <= minVnd) {
            return BigDecimal.valueOf(minVnd);
        }
        long span = maxVnd - minVnd;
        long raw = minVnd + (Math.abs(random.nextLong()) % (span + 1));
        long roundedThousand = (raw / 1000L) * 1000L;
        return BigDecimal.valueOf(roundedThousand);
    }

    /** Băm SHA-256 chuỗi đầu vào thành hạt giống cố định cho bộ sinh số ngẫu nhiên. */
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
