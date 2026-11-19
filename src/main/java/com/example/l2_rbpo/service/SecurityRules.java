
package com.example.l2_rbpo.service;

import com.example.l2_rbpo.dto.TeamPatchRequest;
import com.example.l2_rbpo.repository.TeamRepository;
import com.example.l2_rbpo.repository.UserRepository;
import org.springframework.stereotype.Component;

@Component("securityRules")
public class SecurityRules {

    private final TeamRepository teamRepository;
    private final UserRepository userRepository;

    public SecurityRules(
            TeamRepository teamRepository,
            UserRepository userRepository
    ) {
        this.teamRepository = teamRepository;
        this.userRepository = userRepository;
    }

    public boolean isCaptain(Long teamId, String username) {

        return teamRepository.findById(teamId)
                .map(team ->
                        team.getCaptain().getUsername()
                                .equals(username))
                .orElse(false);
    }

    public boolean isCaptainId(
            Long captainId,
            String username
    ) {
        return userRepository.findByUsername(username)
                .map(user -> user.getId().equals(captainId))
                .orElse(false);
    }

    public boolean canUpdateTeam(
            Long teamId,
            TeamPatchRequest request,
            String username
    ) {
        if (!isCaptain(teamId, username)) {
            return false;
        }

        if (request.captainId() != null) {
            return isCaptainId(request.captainId(), username);
        }

        return true;
    }

    public boolean isSelf(Long userId, String username) {
        return userRepository.findByUsername(username)
                .map(user -> user.getId().equals(userId))
                .orElse(false);
    }
}