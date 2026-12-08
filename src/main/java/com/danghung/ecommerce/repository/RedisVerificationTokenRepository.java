package com.danghung.ecommerce.repository;

import com.danghung.ecommerce.entity.RedisVerificationToken;
import com.danghung.ecommerce.enums.VerifyType;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface RedisVerificationTokenRepository extends CrudRepository<RedisVerificationToken, String> {
    List<RedisVerificationToken> findByUserIdAndVerifyType(String userId, VerifyType verifyType);
}
