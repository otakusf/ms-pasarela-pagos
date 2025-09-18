package ec.edu.ucuenca.mspasarelapagos.model.customhibernate;

import java.io.IOException;

import org.hibernate.HibernateException;
import org.hibernate.service.UnknownUnwrapTypeException;
import org.hibernate.type.AbstractSingleColumnStandardBasicType;
import org.hibernate.type.descriptor.WrapperOptions;
import org.hibernate.type.descriptor.java.BasicJavaType;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.vladmihalcea.hibernate.type.json.internal.JsonBinaryJdbcTypeDescriptor;

import ec.edu.ucuenca.mspasarelapagos.model.interfaces.ProductVirtualKeyBody;

public class ProductVirtualKeyBodyType extends AbstractSingleColumnStandardBasicType<ProductVirtualKeyBody> {
    private static final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    public ProductVirtualKeyBodyType() {
        super(JsonBinaryJdbcTypeDescriptor.INSTANCE, new ProductVirtualKeyBodyJavaType()); // Changed to
                                                                                           // JsonBinaryJdbcType
    }

    @Override
    public String getName() {
        return "keyBody"; // Lowercase for consistency
    }

    private static class ProductVirtualKeyBodyJavaType implements BasicJavaType<ProductVirtualKeyBody> {
        @Override
        public Class<?> getJavaType() {
            return ProductVirtualKeyBody.class;
        }

        @Override
        public ProductVirtualKeyBody fromString(CharSequence json) {
            try {
                return mapper.readValue(json.toString(), ProductVirtualKeyBody.class);
            } catch (Exception e) {
                throw new HibernateException("Failed to deserialize ProductVirtualKeyBody", e);
            }
        }

        @Override
        public <X> X unwrap(ProductVirtualKeyBody value, Class<X> type, WrapperOptions options) {
            if (value == null)
                return null;
            if (type.isAssignableFrom(byte[].class)) {
                try {
                    return type.cast(mapper.writeValueAsBytes(value)); // Return as byte[] for jsonb
                } catch (JsonProcessingException e) {
                    throw new UnknownUnwrapTypeException(type);
                }
            }
            throw new UnknownUnwrapTypeException(type);
        }

        @Override
        public <X> ProductVirtualKeyBody wrap(X value, WrapperOptions options) {
            if (value == null) {
                return null;
            }
            if (value instanceof byte[]) {
                try {
                    return mapper.readValue((byte[]) value, ProductVirtualKeyBody.class);
                } catch (IOException e) {
                    throw new HibernateException("Failed to deserialize PaymentConfiguration", e);
                }
            }
            throw new UnknownUnwrapTypeException(value.getClass());
        }
    }
}
