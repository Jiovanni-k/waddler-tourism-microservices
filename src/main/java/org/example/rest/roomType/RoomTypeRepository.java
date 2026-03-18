package org.example.rest.roomType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RoomTypeRepository extends JpaRepository<RoomType, Long>, JpaSpecificationExecutor<RoomType> {

    List<RoomType> findByHotel_Id(Long hotelId);

    List<RoomType> findByHotel_IdAndActiveTrue(Long hotelId);

    boolean existsByHotel_IdAndName(Long hotelId, String name);
}