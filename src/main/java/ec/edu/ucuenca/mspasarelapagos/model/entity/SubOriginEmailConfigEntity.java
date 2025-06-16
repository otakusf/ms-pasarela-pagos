// package ec.edu.ucuenca.mspasarelapagos.model.entity;
//
// import ec.edu.ucuenca.ucuenca.generico.auditoria.modelado.Auditoria;
// import jakarta.persistence.CascadeType;
// import jakarta.persistence.Column;
// import jakarta.persistence.Entity;
// import jakarta.persistence.FetchType;
// import jakarta.persistence.GeneratedValue;
// import jakarta.persistence.GenerationType;
// import jakarta.persistence.Id;
// import jakarta.persistence.JoinColumn;
// import jakarta.persistence.ManyToOne;
// import jakarta.persistence.Table;
// import lombok.AllArgsConstructor;
// import lombok.Getter;
// import lombok.NoArgsConstructor;
// import lombok.Setter;
// import org.hibernate.annotations.Comment;
// import org.hibernate.envers.Audited;
//
// import java.io.Serializable;
//
// /**
// * Class model object origin entity
// *
// * @author jonnathan.valdez, mayra.llanos
// * @version 1.0
// */
//
// @Setter
// @Getter
// @Entity
// @Table(name = "sub_origin_email_config")
// @NoArgsConstructor
// @AllArgsConstructor
// @Audited
// public class SubOriginEmailConfigEntity extends Auditoria implements
// Serializable {
//
// // This could also be just a simple many to many relationship.... but the
// // "Auditoria" frameworks is requiered so an entity it is
//
// @Comment("Sub Origin Id")
// @Id
// @GeneratedValue(strategy = GenerationType.IDENTITY)
// @Column(name = "id_sub_origin_virtual_key")
// private Long idSubOriginVirtualKey;
//
// @ManyToOne
// @JoinColumn(name = "product_virtual_key_id")
// ProductVirtualKeyEntity product;
//
// @ManyToOne
// @JoinColumn(name = "sub_origin_id")
// SubOriginEntity subOrigin;
//
// }
