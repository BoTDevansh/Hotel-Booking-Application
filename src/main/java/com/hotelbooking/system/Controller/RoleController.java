package com.hotelbooking.system.Controller;

import com.hotelbooking.system.Exception.RoleAlreadyExistsException;
import com.hotelbooking.system.Model.Role;
import com.hotelbooking.system.Model.User;
import com.hotelbooking.system.Service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.http.HttpStatus.FOUND;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/role")
public class RoleController {

    private final RoleService roleService;

    @GetMapping("/all-roles")
    public ResponseEntity<List<Role>> getAllRoles(){
        return new ResponseEntity<>(roleService.getAllRoles(), FOUND);
    }

    @PostMapping("/create-role")
    public ResponseEntity<String> createRole(@RequestBody Role role){
        roleService.createRole(role);
        return new ResponseEntity<>("Role has been Created ", HttpStatus.OK);
    }

    @DeleteMapping("/delete/{roleId}")
    public ResponseEntity<?> deleteRole(@PathVariable long roleId){
        roleService.deleteRole(roleId);
        return ResponseEntity.ok("Role with id : "+roleId+" has been deleted");
    }

    @DeleteMapping("/removeAllUser/{roleId}")
    public Role removeAllUsersFromRole(@PathVariable long roleId){
        return roleService.removeAllUserFromRole(roleId);
    }

    @DeleteMapping("/remove-user-from-role/")
    public User removeUserFromRole(@RequestParam("roleId") long roleId, @RequestParam("userId") long userId){
        return roleService.removeUserFromRole(roleId,userId);
    }

    @PostMapping("/assign-role-to-user")
    public User assignUserToRole(@RequestParam("roleId")long roleId, @RequestParam("userId") long userId){
        return roleService.assignRoleToUser(roleId,userId);
    }
    
}
