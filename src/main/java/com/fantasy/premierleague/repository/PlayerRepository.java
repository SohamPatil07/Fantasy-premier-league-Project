package com.fantasy.premierleague.repository;
import com.fantasy.premierleague.entity.*;
import org.springframework.data.jpa.repository.*;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.query.Param;
public interface PlayerRepository extends JpaRepository<Player, Long> {
  @Query("select p from Player p where lower(p.name) like lower(concat('%', :q, '%')) and (:club = '' or p.club = :club) and (:pos is null or p.position = :pos)")
  List<Player> search(@Param("q") String q, @Param("club") String club, @Param("pos") Position pos, Sort sort);
  @Query("select distinct p.club from Player p order by p.club")
  List<String> clubs();
}
