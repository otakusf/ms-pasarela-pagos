package ec.edu.ucuenca.mspasarelapagos.service;

import java.util.List;
import java.util.Map;

import ec.edu.ucuenca.mspasarelapagos.model.dto.CreateVirtualKeyDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.UpdateVirtualKeyDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.ProductVirtualKeyEntity;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.ProductVirtualKeyBody;

/**
 * Class service to Type coupon
 * 
 * @author jonnathan.valdez
 * @version 1.0
 */
public interface ProductVirtualKeyService {
    /**
     * Method to create a type coupon
     * 
     * @param typeCoupon the data transfer object containing the information to
     *                   create a type coupon
     * @return TypeCouponDto the created type coupon
     */
    // public ProductVirtualKeyEntity getVirtualKey(Long originId, Map<String,
    // Object> key_body);
    public ProductVirtualKeyEntity getVirtualKey(Long originId, ProductVirtualKeyBody key_body);

    // public ProductVirtualKeyEntity getVirtualKey(Map<String, Object> key_body);
    public ProductVirtualKeyEntity getVirtualKey(ProductVirtualKeyBody key_body);

    public ProductVirtualKeyEntity getOrCreateVirtualKey(Long originId, ProductVirtualKeyBody key_body);

    public ProductVirtualKeyEntity createVirtualKey(CreateVirtualKeyDTO createVirtualKeyDTO);

    public ProductVirtualKeyEntity deleteVirtualKey(Long originId, ProductVirtualKeyBody key_body);

    public ProductVirtualKeyEntity updateVirtualKey(UpdateVirtualKeyDTO virtualKeyEntity);

    public List<ProductVirtualKeyEntity> updateAllVirtualKey(List<UpdateVirtualKeyDTO> virtualKeyEntity);

}
