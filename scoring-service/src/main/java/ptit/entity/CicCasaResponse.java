package ptit.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class CicCasaResponse {

    private String legalDocNumber;
    private String cif;
    private String fullName;
    private LocalDateTime fetchedAt;

    private CicSummaryDto cic;
    private CasaSummaryDto casa;

    public static class CicSummaryDto {
        private String status;            // SUCCESS / NOT_FOUND / ERROR
        private String creditScore;       // Điểm CIC (nếu có)
        private String highestDebtGroup;  // Nhóm nợ cao nhất: NHOM_1 .. NHOM_5
        private BigDecimal totalDebt;     // Tổng dư nợ vay (VND)
        private BigDecimal overdueAmount; // Tổng nợ quá hạn (VND)
        private Integer institutionCount; // Số TCTD có quan hệ tín dụng
        private String reportDate;        // Ngày báo cáo CIC
        private String note;              // Ghi chú / thông báo nếu có

        // Getters & Setters
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getCreditScore() { return creditScore; }
        public void setCreditScore(String creditScore) { this.creditScore = creditScore; }
        public String getHighestDebtGroup() { return highestDebtGroup; }
        public void setHighestDebtGroup(String highestDebtGroup) { this.highestDebtGroup = highestDebtGroup; }
        public BigDecimal getTotalDebt() { return totalDebt; }
        public void setTotalDebt(BigDecimal totalDebt) { this.totalDebt = totalDebt; }
        public BigDecimal getOverdueAmount() { return overdueAmount; }
        public void setOverdueAmount(BigDecimal overdueAmount) { this.overdueAmount = overdueAmount; }
        public Integer getInstitutionCount() { return institutionCount; }
        public void setInstitutionCount(Integer institutionCount) { this.institutionCount = institutionCount; }
        public String getReportDate() { return reportDate; }
        public void setReportDate(String reportDate) { this.reportDate = reportDate; }
        public String getNote() { return note; }
        public void setNote(String note) { this.note = note; }
    }

    public static class CasaSummaryDto {
        private String status;              // SUCCESS / NOT_FOUND / ERROR
        private Integer accountCount;       // Số tài khoản CASA
        private BigDecimal totalBalance;    // Tổng số dư hiện tại (VND)
        private BigDecimal avgBalance3m;    // Số dư bình quân 3 tháng (VND)
        private BigDecimal avgBalance6m;    // Số dư bình quân 6 tháng (VND)
        private BigDecimal monthlyInflowAvg;// Dòng tiền vào bình quân/tháng (VND)
        private List<CasaAccountItemDto> accounts;

        // Getters & Setters
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public Integer getAccountCount() { return accountCount; }
        public void setAccountCount(Integer accountCount) { this.accountCount = accountCount; }
        public BigDecimal getTotalBalance() { return totalBalance; }
        public void setTotalBalance(BigDecimal totalBalance) { this.totalBalance = totalBalance; }
        public BigDecimal getAvgBalance3m() { return avgBalance3m; }
        public void setAvgBalance3m(BigDecimal avgBalance3m) { this.avgBalance3m = avgBalance3m; }
        public BigDecimal getAvgBalance6m() { return avgBalance6m; }
        public void setAvgBalance6m(BigDecimal avgBalance6m) { this.avgBalance6m = avgBalance6m; }
        public BigDecimal getMonthlyInflowAvg() { return monthlyInflowAvg; }
        public void setMonthlyInflowAvg(BigDecimal monthlyInflowAvg) { this.monthlyInflowAvg = monthlyInflowAvg; }
        public List<CasaAccountItemDto> getAccounts() { return accounts; }
        public void setAccounts(List<CasaAccountItemDto> accounts) { this.accounts = accounts; }
    }

    public static class CasaAccountItemDto {
        private String accountNumber;
        private String currency;
        private BigDecimal currentBalance;
        private String accountStatus;

        // Getters & Setters
        public String getAccountNumber() { return accountNumber; }
        public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }
        public String getCurrency() { return currency; }
        public void setCurrency(String currency) { this.currency = currency; }
        public BigDecimal getCurrentBalance() { return currentBalance; }
        public void setCurrentBalance(BigDecimal currentBalance) { this.currentBalance = currentBalance; }
        public String getAccountStatus() { return accountStatus; }
        public void setAccountStatus(String accountStatus) { this.accountStatus = accountStatus; }
    }

    // Getters & Setters của CicCasaResponse
    public String getLegalDocNumber() { return legalDocNumber; }
    public void setLegalDocNumber(String legalDocNumber) { this.legalDocNumber = legalDocNumber; }
    public String getCif() { return cif; }
    public void setCif(String cif) { this.cif = cif; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public LocalDateTime getFetchedAt() { return fetchedAt; }
    public void setFetchedAt(LocalDateTime fetchedAt) { this.fetchedAt = fetchedAt; }
    public CicSummaryDto getCic() { return cic; }
    public void setCic(CicSummaryDto cic) { this.cic = cic; }
    public CasaSummaryDto getCasa() { return casa; }
    public void setCasa(CasaSummaryDto casa) { this.casa = casa; }
}