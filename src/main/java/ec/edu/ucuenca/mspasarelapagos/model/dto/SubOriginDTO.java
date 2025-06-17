// package ec.edu.ucuenca.mspasarelapagos.model.dto;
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
// import jakarta.persistence.OneToMany;
// import jakarta.persistence.Table;
// import jakarta.validation.constraints.NotNull;
// import lombok.AllArgsConstructor;
// import lombok.Builder;
// import lombok.Getter;
// import lombok.NoArgsConstructor;
// import lombok.Setter;
// import org.hibernate.annotations.Comment;
// import org.hibernate.envers.Audited;
//
// import com.fasterxml.jackson.annotation.JsonBackReference;
// import com.fasterxml.jackson.annotation.JsonManagedReference;
//
// import java.io.Serializable;
// import java.util.List;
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
// @AllArgsConstructor
// @NoArgsConstructor
// @Builder
// public class SubOriginDTO {
// /**
// * id origin
// */
// private Long idSubOrigin;
//
// private String name;
//
// private Long originId;
//
// @Comment("List of emails")
// @OneToMany(mappedBy = "subOrigin", cascade = CascadeType.ALL, fetch =
// FetchType.LAZY)
// @JsonManagedReference
// private List<SubOriginEmailEntity> emails;
//
// @OneToMany(mappedBy = "subOrigin")
// List<SubOriginEmailConfigEntity> subOriginConfigs;
//
// }
