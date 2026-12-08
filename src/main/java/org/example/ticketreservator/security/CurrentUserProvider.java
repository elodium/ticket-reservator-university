package org.example.ticketreservator.security;

import org.example.ticketreservator.user.User;

public interface CurrentUserProvider {
    User getCurrentUser();
}
