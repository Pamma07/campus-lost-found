package com.campus.lostfound.repo;

import com.campus.lostfound.model.*;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ItemRepository extends JpaRepository<Item, Long> {

    @Query("""
        select i from Item i
        where (:type is null or i.type = :type)
          and (:status is null or i.status = :status)
          and (:q is null or lower(i.title) like lower(concat('%', :q, '%'))
               or lower(i.description) like lower(concat('%', :q, '%'))
               or lower(i.location) like lower(concat('%', :q, '%')))
        """)
    List<Item> search(@Param("type") ItemType type, @Param("status") ItemStatus status,
                      @Param("q") String q, Sort sort);

    List<Item> findByReporterIdOrderByCreatedAtDesc(Long reporterId);
}
