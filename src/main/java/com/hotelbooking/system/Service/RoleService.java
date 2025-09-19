package com.hotelbooking.system.Service;


import com.hotelbooking.system.Model.Role;
import com.hotelbooking.system.Model.User;

import java.util.List;

public interface RoleService {

    List<Role> getAllRoles();

    Role createRole(Role role);

    void deleteRole(long roleId);

    Role findRoleByName(String name);

    User removeUserFromRole(long roleId, long userId);

    User assignRoleToUser(long roleId, long userId);

    Role removeAllUserFromRole(long roleId);
}
