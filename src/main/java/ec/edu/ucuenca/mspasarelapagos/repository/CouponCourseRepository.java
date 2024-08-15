package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponCourseEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CouponCourseRepository extends JpaRepository<CouponCourseEntity,Long> {

        //CouponCourse findByIdCouponCourse(int idCouponCourse);
}
