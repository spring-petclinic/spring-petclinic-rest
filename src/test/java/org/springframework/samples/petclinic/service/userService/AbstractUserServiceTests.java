package org.springframework.samples.petclinic.service.userService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.samples.petclinic.model.Role;
import org.springframework.samples.petclinic.model.User;
import org.springframework.samples.petclinic.service.UserService;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

public abstract class AbstractUserServiceTests {

    @Autowired
    private UserService userService;

    @BeforeEach
    public void init() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void shouldAddUser() throws Exception {
        User user = new User();
        user.setUsername("username");
        user.setPassword("password");
        user.setEnabled(true);
        user.addRole("OWNER_ADMIN");

        userService.saveUser(user);
        assertThat(user.getRoles().parallelStream().allMatch(role -> role.getName().startsWith("ROLE_")), is(true));
        assertThat(user.getRoles().parallelStream().allMatch(role -> role.getUser() != null), is(true));
    }

    @Test
    public void shouldRejectUserWithoutRoles() {
        User user = new User();
        user.setUsername("noroles");
        user.setPassword("password");
        user.setEnabled(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> userService.saveUser(user));
        assertThat(ex.getMessage(), is("User must have at least a role set!"));
    }

    @Test
    public void shouldRejectUserWithEmptyRoles() {
        User user = new User();
        user.setUsername("emptyroles");
        user.setPassword("password");
        user.setEnabled(true);
        user.setRoles(new HashSet<>());

        assertThrows(IllegalArgumentException.class, () -> userService.saveUser(user));
    }

    @Test
    public void shouldNotDuplicateRolePrefix() {
        User user = new User();
        user.setUsername("prefixed");
        user.setPassword("password");
        user.setEnabled(true);
        user.addRole("ROLE_VET_ADMIN");
        user.addRole("OWNER_ADMIN");

        userService.saveUser(user);

        Set<String> roleNames = user.getRoles().stream().map(Role::getName).collect(Collectors.toSet());
        assertThat(roleNames, is(Set.of("ROLE_VET_ADMIN", "ROLE_OWNER_ADMIN")));
        assertThat(user.getRoles().stream().allMatch(role -> role.getUser() == user), is(true));
    }
}
