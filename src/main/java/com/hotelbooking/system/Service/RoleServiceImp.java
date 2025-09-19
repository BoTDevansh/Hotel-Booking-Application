package com.hotelbooking.system.Service;

import com.hotelbooking.system.Exception.ResourceNotFoundException;
import com.hotelbooking.system.Model.Role;
import com.hotelbooking.system.Model.User;
import com.hotelbooking.system.Repository.RoleRepository;
import com.hotelbooking.system.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoleServiceImp implements RoleService{

    private final RoleRepository roleRepository;

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    @Override
    @Transactional
    public Role createRole(Role role) {
        String roleName = role.getName().toUpperCase();
        if (roleRepository.existsByName(roleName)){
            throw new IllegalStateException("This role already exists");
        }
        Role newRole = new Role(roleName);
        return roleRepository.save(newRole);
    }

    @Override
    @Transactional
    public void deleteRole(long roleId) {
        removeAllUserFromRole(roleId);
        roleRepository.deleteById(roleId);
    }

    @Override
    @Transactional(readOnly = true)
    public Role findRoleByName(String name) {
        return roleRepository.findByName(name).orElseThrow(() -> new ResourceNotFoundException("Role with name "+name+" not found"));
    }

    @Override
    @Transactional
    public User removeUserFromRole(long roleId, long userId) {
        Role role = roleRepository.findById(roleId).orElseThrow(()
                -> new ResourceNotFoundException("Role with id : "+ roleId+" doesn't exists"));
        User user = userRepository.findById(userId).orElseThrow(()
                -> new ResourceNotFoundException("User with id : "+ userId+" doesn't exists"));
        if (!role.getUsers().contains(user)) throw new IllegalStateException("User does not have this role!");
        role.removeUserFromRole(user);
        roleRepository.save(role);
        return user;
    }

    @Override
    @Transactional
    public User assignRoleToUser(long roleId, long userId) {
        Role role = roleRepository.findById(roleId).orElseThrow(()
                -> new ResourceNotFoundException("Role with id : "+ roleId+" doesn't exists"));
        User user = userRepository.findById(userId).orElseThrow(()
                -> new ResourceNotFoundException("User with id : "+ userId+" doesn't exists"));
        if (role.getUsers().contains(user)) throw new IllegalStateException("User already have this role!");
        role.assignRoleToUser(user);
        roleRepository.save(role);
        return user;
    }

    @Override
    @Transactional
    public Role removeAllUserFromRole(long roleId) {
        Role role = roleRepository.findById(roleId).orElseThrow(()
                -> new ResourceNotFoundException("Role with id : "+ roleId+" doesn't exists"));
        role.removeAllUsersFromRole();
        return roleRepository.save(role);
    }
}
