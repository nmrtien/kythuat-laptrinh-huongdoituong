package ptit.entity;

/**
 * Yêu cầu tra cứu CIC/CASA.
 * Cần ít nhất một trong các thông tin: số giấy tờ, CIF hoặc mã hồ sơ.
 */
public class CicCasaFetchRequest {
    /** Mã hồ sơ. */
    private String applicationId;
    /** Mã khách hàng (CIF). */
    private String cif;
    /** Loại giấy tờ pháp lý. */
    private String legalDocType;
    /** Số giấy tờ pháp lý. */
    private String legalDocNumber;

    // Getters & Setters
    public String getApplicationId() { return applicationId; }
    public void setApplicationId(String applicationId) { this.applicationId = applicationId; }
    public String getCif() { return cif; }
    public void setCif(String cif) { this.cif = cif; }
    public String getLegalDocType() { return legalDocType; }
    public void setLegalDocType(String legalDocType) { this.legalDocType = legalDocType; }
    public String getLegalDocNumber() { return legalDocNumber; }
    public void setLegalDocNumber(String legalDocNumber) { this.legalDocNumber = legalDocNumber; }
}
