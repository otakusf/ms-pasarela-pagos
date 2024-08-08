package ec.edu.ucuenca.mspasarelapagos.config.auditoria;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import org.hibernate.envers.DefaultRevisionEntity;
import org.hibernate.envers.RevisionEntity;


/**
 *
 * @author Ucuenca
 */

@Entity
@RevisionEntity(AuditRevisionListener.class)
@Table(name = "auditentity", schema = "auditoria")
public class AuditEntityConfiguracionesServicios extends DefaultRevisionEntity {

    /**
     *
     */
    private static final long serialVersionUID = 1L;

    @Column(name="username", columnDefinition = "TEXT")
    private String username;

    @Column(name="ip", columnDefinition = "TEXT")
    private String ip;

    @Column(name="cliente", columnDefinition = "TEXT")
    private String cliente;

    @Column(name="url", columnDefinition = "TEXT")
    private String url;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public String getCliente() {
        return cliente;
    }

    public void setCliente(String cliente) {
        this.cliente = cliente;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }




}