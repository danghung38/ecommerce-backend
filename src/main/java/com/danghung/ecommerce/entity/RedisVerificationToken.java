package com.danghung.ecommerce.entity;
import com.danghung.ecommerce.enums.VerifyType;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.TimeToLive;
import org.springframework.data.redis.core.index.Indexed;

import java.io.Serializable;
import java.util.concurrent.TimeUnit;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@RedisHash("verification_token")
public class RedisVerificationToken implements Serializable {

    @Id
    String secretKey;

    @Indexed
    String userId;

    @Indexed
    VerifyType verifyType;

    @TimeToLive(unit = TimeUnit.SECONDS)
    Long ttl;
}
