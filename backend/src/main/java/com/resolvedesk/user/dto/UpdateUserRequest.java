package com.resolvedesk.user.dto;

import com.resolvedesk.user.Role;

/** Admin update of a user. Null fields are left unchanged. */
public record UpdateUserRequest(Role role, Boolean active) {
}
