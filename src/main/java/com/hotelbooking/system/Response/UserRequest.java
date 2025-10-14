package com.hotelbooking.system.Response;

import com.hotelbooking.system.Model.Role;
import com.hotelbooking.system.Model.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import javax.swing.plaf.PanelUI;
import java.util.Set;

@Data
public class UserRequest {

    @NotBlank
    public String firstName;

    @NotBlank
    public String lastName;

    @Email
    @NotBlank
    public String  email;

    public Set<Role> roles;

    public UserRequest(User user){
        this.firstName = user.getFirstName();
        this.lastName = user.getLastName();
        this.email = user.getEmail();
        this.roles = user.getRoles();
    }
}
