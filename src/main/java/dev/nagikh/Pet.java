package dev.nagikh;

import jakarta.persistence.JoinColumn;
import jakarta.validation.constraints.NotBlank;

public class Pet {
    private Long id;
    @NotBlank
    private String name;
    @JoinColumn(name = "user_id")
    private Long user;

    public Pet(String name, Long user, Long id) {
        this.name = name;
        this.user = user;
        this.id = id;
    }

    public Pet() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getUserId() {
        return user;
    }

    public void setUserId(Long user) {
        this.user = user;
    }
}
