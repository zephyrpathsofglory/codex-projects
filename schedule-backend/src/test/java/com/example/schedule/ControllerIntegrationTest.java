package com.example.schedule;

import com.example.schedule.model.GroupEntity;
import com.example.schedule.model.ScheduleEntity;
import com.example.schedule.model.ScheduleType;
import com.example.schedule.model.ShiftType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class ControllerIntegrationTest {
        @Autowired
        MockMvc mockMvc;

        @Autowired
        ObjectMapper objectMapper;

        @Test
        void userAndGroupCrudEndpointsWorkWithPermissionHeader() throws Exception {
                mockMvc.perform(post("/users")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(Map.of("account", "owner"))))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").exists())
                                .andExpect(jsonPath("$.account").value("owner"));

                GroupEntity group = new GroupEntity();
                group.setName("Ops");
                group.setGroupCode("OPS");
                group.setGroupOwner(1L);
                group.setMemberIds(List.of(2L));

                String groupBody = mockMvc.perform(post("/groups")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(group)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.name").value("Ops"))
                                .andReturn().getResponse().getContentAsString();
                Long groupId = objectMapper.readTree(groupBody).path("id").asLong();

                group.setName("Ops Updated");
                mockMvc.perform(put("/groups/{id}", groupId)
                                .header("X-User-Id", "2")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(group)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.name").value("Ops Updated"));

                mockMvc.perform(put("/groups/{id}", groupId)
                                .header("X-User-Id", "9")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(group)))
                                .andExpect(status().isForbidden());

                mockMvc.perform(get("/groups"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.length()", greaterThanOrEqualTo(1)));
                mockMvc.perform(get("/groups/details")).andExpect(status().isOk());
                mockMvc.perform(delete("/groups/{id}", groupId).header("X-User-Id", "1"))
                                .andExpect(status().isOk());
        }

        @Test
        void scheduleEndpointsCreateListUpdateAndRejectUnauthorizedActors() throws Exception {
                ScheduleEntity schedule = new ScheduleEntity();
                schedule.setScheduleType(ScheduleType.PRODUCT);
                schedule.setShiftType(ShiftType.FLEX);
                schedule.setStartTimestamp(LocalDateTime.of(2026, 5, 6, 9, 0));
                schedule.setEndTimestamp(LocalDateTime.of(2026, 5, 6, 10, 0));
                schedule.setProductTreeLevel(1);
                schedule.setProductTreeCode(List.of("P1"));
                schedule.setProductTreeName(List.of("Product"));
                schedule.setFirstResponsibleMan(11L);
                schedule.setSecondResponsibleMan(12L);
                schedule.setCreator(10L);
                schedule.setAdminIds(List.of(13L));

                Map<String, Object> batch = Map.ofEntries(
                                Map.entry("scheduleType", "PRODUCT"),
                                Map.entry("shiftType", "FLEX"),
                                Map.entry("productTreeLevel", 1),
                                Map.entry("productTreeCode", List.of("P1")),
                                Map.entry("productTreeName", List.of("Product")),
                                Map.entry("businessType", "product"),
                                Map.entry("name", "api flex"),
                                Map.entry("enterpriseId", "ent"),
                                Map.entry("creator", 10),
                                Map.entry("adminIds", List.of(13)),
                                Map.entry("flexDurations", List.of(Map.of(
                                                "startTimestamp", "2026-05-06T09:00:00",
                                                "endTimestamp", "2026-05-06T10:00:00",
                                                "periodName", "A",
                                                "firstResponsibleMan", 11,
                                                "secondResponsibleMan", 12))));

                String body = mockMvc.perform(post("/schedules/batch")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(batch)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.length()").value(1))
                                .andReturn().getResponse().getContentAsString();
                Long id = objectMapper.readTree(body).get(0).path("id").asLong();

                schedule.setName("updated");
                mockMvc.perform(put("/schedules/{id}", id)
                                .header("X-User-Id", "11")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(schedule)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.name").value("updated"));

                mockMvc.perform(delete("/schedules/{id}", id).header("X-User-Id", "99"))
                                .andExpect(status().isForbidden());
                mockMvc.perform(get("/schedules")).andExpect(status().isOk());
                mockMvc.perform(get("/schedules/details")).andExpect(status().isOk());
                mockMvc.perform(delete("/schedules/{id}", id).header("X-User-Id", "13"))
                                .andExpect(status().isOk());
        }
}
