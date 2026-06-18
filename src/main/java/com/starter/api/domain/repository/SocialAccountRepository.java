package com.starter.api.domain.repository;

import com.starter.api.domain.entity.SocialAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SocialAccountRepository extends JpaRepository<SocialAccount, String> {

    Optional<SocialAccount> findByProviderAndProviderId(String provider, String providerId);
    List<SocialAccount> findByUserId(String userId);
}
