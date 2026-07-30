package com.aijobhunter.identity.infrastructure;

import com.aijobhunter.common.port.MemberCountPort;
import com.aijobhunter.identity.repo.UserAccountRepository;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class MemberCountAdapter implements MemberCountPort {

    private final UserAccountRepository userAccountRepository;

    public MemberCountAdapter(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    @Override
    public long countActiveMembers(UUID tenantId) {
        return userAccountRepository.countByTenantIdAndDeletedAtIsNull(tenantId);
    }
}
