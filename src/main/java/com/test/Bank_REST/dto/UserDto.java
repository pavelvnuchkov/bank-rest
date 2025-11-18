package com.test.Bank_REST.dto;

import com.test.Bank_REST.entity.Role;
import com.test.Bank_REST.entity.StatusUser;

import java.util.Objects;

public class UserDto {

    private String name;
    private String surname;
    private String password;
    private Role role;
    private StatusUser statusUser;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSurname() {
        return surname;
    }

    public void setSurname(String surname) {
        this.surname = surname;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public StatusUser getStatusUser() {
        return statusUser;
    }

    public void setStatusUser(StatusUser statusUser) {
        this.statusUser = statusUser;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserDto userDto = (UserDto) o;
        return Objects.equals(name, userDto.name) && Objects.equals(surname, userDto.surname) && Objects.equals(password, userDto.password) && role == userDto.role && statusUser == userDto.statusUser;
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, surname, password, role, statusUser);
    }

    @Override
    public String toString() {
        return "UserDto{" +
                "name='" + name + '\'' +
                ", surname='" + surname + '\'' +
                ", password='" + password + '\'' +
                ", role=" + role +
                ", statusUser=" + statusUser +
                '}';
    }
}
