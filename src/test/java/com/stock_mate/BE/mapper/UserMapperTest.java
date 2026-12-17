package com.stock_mate.BE.mapper;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.stock_mate.BE.dto.response.UserResponse;
import com.stock_mate.BE.dto.response.UserSimpleResponse;
import com.stock_mate.BE.entity.Role;
import com.stock_mate.BE.entity.User;
import com.stock_mate.BE.enums.UserStatus;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class UserMapperTest {

    private final UserMapper userMapper = Mappers.getMapper(UserMapper.class);

    @Test
    void toDto_mapsManagerToUserSimpleResponse() throws Exception {
        Role managerRole = new Role();
        managerRole.setName("MANAGER");

        User grandManager = new User();
        grandManager.setUserID("u-0");
        grandManager.setUsername("boss");

        User manager = new User();
        manager.setUserID("u-1");
        manager.setUsername("alice");
        manager.setImage("https://example.com/alice.png");
        manager.setStatus(UserStatus.ACTIVE);
        manager.setRole(managerRole);
        manager.setManager(grandManager);

        Role staffRole = new Role();
        staffRole.setName("STAFF");

        User staff = new User();
        staff.setUserID("u-2");
        staff.setUsername("bob");
        staff.setImage("https://example.com/bob.png");
        staff.setStatus(UserStatus.ACTIVE);
        staff.setRole(staffRole);
        staff.setManager(manager);
        staff.setCreateDate(LocalDate.of(2026, 12, 17));
        staff.setUpdateDate(LocalDate.of(2026, 12, 17));

        UserResponse dto = userMapper.toDto(staff);

        assertThat(dto.userID()).isEqualTo("u-2");
        assertThat(dto.username()).isEqualTo("bob");
        assertThat(dto.role()).isEqualTo("STAFF");
        assertThat(dto.manager()).isEqualTo(new UserSimpleResponse(
                "u-1",
                "alice",
                "https://example.com/alice.png",
                UserStatus.ACTIVE,
                "MANAGER"
        ));

        ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
        JsonNode json = objectMapper.readTree(objectMapper.writeValueAsString(dto));
        assertThat(json.get("manager").get("userID").asText()).isEqualTo("u-1");
        assertThat(json.get("manager").get("username").asText()).isEqualTo("alice");
        assertThat(json.get("manager").get("role").asText()).isEqualTo("MANAGER");
        assertThat(json.get("createDate").asText()).isEqualTo("17-12-2026");
    }

    @Test
    void toDto_handlesNullManagerAndNullRole() {
        User user = new User();
        user.setUserID("u-3");
        user.setUsername("solo");
        user.setStatus(UserStatus.ACTIVE);

        UserResponse dto = userMapper.toDto(user);

        assertThat(dto.userID()).isEqualTo("u-3");
        assertThat(dto.role()).isNull();
        assertThat(dto.manager()).isNull();
    }
}
