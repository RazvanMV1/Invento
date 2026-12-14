package ro.invento.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "distributors")
@JsonRootName("distributor")
@JsonIgnoreProperties(ignoreUnknown = true)
public class Distributor {

    @Id
    @NotNull
    @JsonProperty("id")
    private UUID id;

    @NotBlank
    @Column(nullable = false)
    @JsonProperty("name")
    private String name;

    @NotBlank
    @Column(nullable = false)
    @JsonProperty("contact")
    private String contact;

    protected Distributor() {
    }

    public Distributor(UUID id, String name, String contact) {
        this.id = id;
        this.name = name;
        this.contact = contact;
    }

    public UUID id() {
        return id;
    }

    public String name() {
        return name;
    }

    public String contact() {
        return contact;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getContact() {
        return contact;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Distributor other)) return false;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}

