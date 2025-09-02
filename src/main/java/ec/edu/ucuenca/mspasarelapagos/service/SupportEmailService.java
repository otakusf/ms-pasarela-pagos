package ec.edu.ucuenca.mspasarelapagos.service;

import java.util.List;

import ec.edu.ucuenca.mspasarelapagos.model.dto.SupportEmailDto;

/**
 * Class service to Origin
 * 
 * @author mayra.llanos
 * @version 1.0
 */
public interface SupportEmailService {

    public SupportEmailDto findById(Long id);

    public SupportEmailDto create(SupportEmailDto request);

    public SupportEmailDto update(SupportEmailDto request);

    public void delete(Long id);

    public List<SupportEmailDto> findByOriginId(Long originId);

}
