package ec.edu.ucuenca.mspasarelapagos.config.auditoria;

import jakarta.servlet.http.HttpServletRequest;
import org.hibernate.envers.RevisionListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;


public class AuditRevisionListener implements RevisionListener {

    public Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public void newRevision(Object revisionEntity) {
        try{
            final AuditEntityConfiguracionesServicios auditEntity = (AuditEntityConfiguracionesServicios) revisionEntity;

            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();

            String usuario = request.getSession().getAttribute("usuario").toString();
            String ip = request.getSession().getAttribute("ip").toString();
            String cliente = request.getSession().getAttribute("cliente").toString();
            String url = request.getSession().getAttribute("url").toString();

            logger.info(" Usuario sesión: ->" + usuario + " cliente: ->" + cliente + " ip: -> " + ip);

            auditEntity.setUsername(usuario);
            auditEntity.setCliente(cliente);
            auditEntity.setIp(ip);
            auditEntity.setUrl(url);

        } catch (Exception e) {

            final AuditEntityConfiguracionesServicios auditEntity = (AuditEntityConfiguracionesServicios) revisionEntity;
            String usuario = "usuarioSinAuditoria";
            String cliente = "clientesinAuditoria";
            String ip = "ipSinAuditoria";
            String url = "urlSinAuditoria";
            logger.info(" Usuario sesión: ->" + usuario + " cliente: ->" + cliente + " ip: -> " + ip);
            auditEntity.setUsername(usuario);
            auditEntity.setCliente(cliente);
            auditEntity.setIp(ip);
            auditEntity.setUrl(url);
        }

    }

}