package com.fooddelivery.auth.repository;

import com.fooddelivery.auth.Entity.RefreshToken;
import com.fooddelivery.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken,Long> {

   void deleteByUserId(Long userId);

   Optional<RefreshToken> findByHashToken (String token);

   List<RefreshToken> findByUserAndRevokedFalse(User user);

   @Modifying(clearAutomatically = true, flushAutomatically = true)
   @Transactional
   @Query("DELETE FROM RefreshToken rt WHERE rt.user = :user")
   void deleteByUser(@Param("user") User user);

}
