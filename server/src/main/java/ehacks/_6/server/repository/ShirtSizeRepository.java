package ehacks._6.server.repository;

import ehacks._6.server.entity.ShirtSize;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ShirtSizeRepository extends JpaRepository<ShirtSize, Byte> {

    Optional<ShirtSize> findBySizeId(Byte sizeId);

    Optional<ShirtSize> findBySizeNameIgnoreCase(String sizeName);

    @Modifying
    @Query("UPDATE ShirtSize s SET s.sizeAmount = s.sizeAmount + 1 WHERE s.sizeId = :sizeId")
    int incrementSizeAmount(@Param("sizeId") Byte sizeId);

    @Modifying
    @Query("UPDATE ShirtSize s SET s.sizeAmount = s.sizeAmount - 1 WHERE s.sizeId = :sizeId AND s.sizeAmount > 0")
    int decrementSizeAmount(@Param("sizeId") Byte sizeId);
}
