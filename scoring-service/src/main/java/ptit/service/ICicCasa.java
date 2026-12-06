package ptit.service;

import ptit.entity.CicCasaFetchRequest;
import ptit.entity.CicCasaResponse;

public interface ICicCasa {

    CicCasaResponse fetchCicCasa(CicCasaFetchRequest request);

}
