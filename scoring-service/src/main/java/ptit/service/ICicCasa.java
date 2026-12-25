package ptit.service;

import ptit.entity.CicCasaFetchRequest;
import ptit.entity.CicCasaResponse;

/** Khai báo nghiệp vụ tra cứu CIC/CASA. */
public interface ICicCasa {

    /** Lấy thông tin CIC/CASA của khách hàng. */
    CicCasaResponse fetchCicCasa(CicCasaFetchRequest request);

}
