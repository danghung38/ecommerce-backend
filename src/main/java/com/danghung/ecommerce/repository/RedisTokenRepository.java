package com.danghung.ecommerce.repository;

import com.danghung.ecommerce.entity.RedisToken;
import org.springframework.data.repository.CrudRepository;

public interface RedisTokenRepository extends CrudRepository<RedisToken, String> {
}