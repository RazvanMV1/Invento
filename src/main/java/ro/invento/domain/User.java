package ro.invento.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "users")
@JsonRootName("user")
@JsonIgnoreProperties(ignoreUnknown = true)
public class User {

    @Id
    @NotNull
    @JsonProperty("id")
    private UUID id;

    @NotBlank
    @Column(nullable = false)
    @JsonProperty("name")
    private String name;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @JsonProperty("role")
    private Role role;

    @JsonProperty("storeId")
    private UUID storeId;

    protected User() {
    }

    public User(UUID id, String name, Role role, UUID storeId) {
        this.id = id;
        this.name = name;
        this.role = role;
        this.storeId = storeId;
    }

    @JsonIgnore
    @AssertTrue(message = "Only managers and cashiers must be assigned to a store")
    public boolean isStoreAssignmentValid() {
        if (role == null) return true;
        boolean employee = role == Role.MANAGER || role == Role.CASHIER;
        return employee == (storeId != null);
    }

    public UUID id() {
        return id;
    }

    public String name() {
        return name;
    }

    public Role role() {
        return role;
    }

    public UUID storeId() {
        return storeId;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Role getRole() {
        return role;
    }

    public UUID getStoreId() {
        return storeId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User other)) return false;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
