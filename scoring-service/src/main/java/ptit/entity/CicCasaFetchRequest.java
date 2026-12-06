package ptit.entity;

public class CicCasaFetchRequest {
    private String applicationId;
    private String cif;
    private String legalDocType;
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
