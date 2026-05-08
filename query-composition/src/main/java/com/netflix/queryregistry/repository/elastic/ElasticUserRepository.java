package com.netflix.queryregistry.repository.elastic;

import com.netflix.queryregistry.model.User;
import com.netflix.queryregistry.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Profile("elastic")
public class ElasticUserRepository implements UserRepository {

    private static final Logger log = LoggerFactory.getLogger(ElasticUserRepository.class);

    @Override
    public List<User> findByEmail(String email) {
        log.info("[Elastic] findByEmail: {}", email);
        return List.of(); // implement et
    }

    @Override
    public List<User> activeInLastNDays(int days) {
        log.info("[Elastic] activeInLastNDays: {}", days);
        return List.of(); // implement et
    }
}
