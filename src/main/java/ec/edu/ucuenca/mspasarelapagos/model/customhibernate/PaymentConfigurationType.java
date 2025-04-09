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

import ec.edu.ucuenca.mspasarelapagos.model.interfaces.PaymentConfiguration;

public class PaymentConfigurationType extends AbstractSingleColumnStandardBasicType<PaymentConfiguration> {
    private static final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    public PaymentConfigurationType() {
        super(JsonBinaryJdbcTypeDescriptor.INSTANCE, new PaymentConfigurationJavaType()); // Changed to
                                                                                          // JsonBinaryJdbcType
    }

    @Override
    public String getName() {
        return "config"; // Lowercase for consistency
    }

    private static class PaymentConfigurationJavaType implements BasicJavaType<PaymentConfiguration> {
        @Override
        public Class<?> getJavaType() {
            return PaymentConfiguration.class;
        }

        @Override
        public PaymentConfiguration fromString(CharSequence json) {
            try {
                return mapper.readValue(json.toString(), PaymentConfiguration.class);
            } catch (Exception e) {
                throw new HibernateException("Failed to deserialize PaymentConfiguration", e);
            }
        }

        @Override
        public <X> X unwrap(PaymentConfiguration value, Class<X> type, WrapperOptions options) {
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
        public <X> PaymentConfiguration wrap(X value, WrapperOptions options) {
            if (value == null) {
                return null;
            }
            if (value instanceof byte[]) {
                try {
                    return mapper.readValue((byte[]) value, PaymentConfiguration.class);
                } catch (IOException e) {
                    throw new HibernateException("Failed to deserialize PaymentConfiguration", e);
                }
            }
            throw new UnknownUnwrapTypeException(value.getClass());
        }
    }
}
