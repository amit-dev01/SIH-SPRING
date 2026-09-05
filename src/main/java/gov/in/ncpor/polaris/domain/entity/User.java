package gov.in.ncpor.polaris.domain.entity;

import gov.in.ncpor.polaris.domain.enums.Role;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

/**
 * User entity representing portal users (Admins, Researchers, Public).
 */
@Entity
@Table(name = "users")
public class User extends BaseAuditableEntity {

    @Column(name = "email", nullable = false, unique = true, length = 255)
    private String email;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 50)
    private Role role = Role.PUBLIC;

    @Column(name = "institution", length = 255)
    private String institution;

    public User() {
    }

    public User(String email, String name, Role role, String institution) {
        this.email = email;
        this.name = name;
        this.role = role != null ? role : Role.PUBLIC;
        this.institution = institution;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String getInstitution() {
        return institution;
    }

    public void setInstitution(String institution) {
        this.institution = institution;
    }
}
